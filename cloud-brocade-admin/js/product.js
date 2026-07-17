// 商品管理
let productModal, deleteModal;
let currentDeleteId = null;
let allData = [];

document.addEventListener('DOMContentLoaded', function() {
    if (!checkAuth()) return;

    productModal = new bootstrap.Modal(document.getElementById('productModal'));
    deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));

    loadData();

    document.getElementById('searchInput').addEventListener('input', debounce(filterData, 300));
    document.getElementById('categoryFilter').addEventListener('change', filterData);
    document.getElementById('confirmDelete').addEventListener('click', confirmDelete);
});

function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

async function loadData() {
    try {
        const category = document.getElementById('categoryFilter').value;
        const result = await productApi.getList(category);
        allData = result.data || [];
        renderTable(allData);
    } catch (error) {
        console.error('加载数据失败:', error);
        alert('加载数据失败: ' + error.message);
    }
}

function renderTable(data) {
    const tbody = document.getElementById('dataTable');

    if (data.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="8" class="text-center py-5">
                    <div class="empty-state">
                        <i class="bi bi-inbox"></i>
                        <p class="mb-0">暂无数据</p>
                    </div>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = data.map(item => `
        <tr>
            <td>${item.id}</td>
            <td>
                <img src="${item.imageUrl || 'https://via.placeholder.com/60'}" class="img-preview" alt="${item.name}">
            </td>
            <td><strong>${item.name}</strong></td>
            <td><span class="badge bg-info">${item.category}</span></td>
            <td><strong class="text-danger">¥${item.price}</strong></td>
            <td>${item.stock}</td>
            <td>
                <span class="${item.status === 1 ? 'badge bg-success' : 'badge bg-secondary'}">
                    ${item.status === 1 ? '上架' : '下架'}
                </span>
            </td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editProduct(${item.id})">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteProduct(${item.id})">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

function filterData() {
    const keyword = document.getElementById('searchInput').value.toLowerCase();
    const category = document.getElementById('categoryFilter').value;

    let filtered = allData;

    if (keyword) {
        filtered = filtered.filter(item =>
            item.name.toLowerCase().includes(keyword) ||
            (item.description && item.description.toLowerCase().includes(keyword))
        );
    }

    if (category) {
        filtered = filtered.filter(item => item.category === category);
    }

    renderTable(filtered);
}

function showAddModal() {
    document.getElementById('productForm').reset();
    document.getElementById('productId').value = '';
    document.getElementById('modalTitle').textContent = '添加商品';
    document.getElementById('imagePreview').style.display = 'none';
    document.getElementById('uploadPlaceholder').style.display = 'block';
    productModal.show();
}

async function editProduct(id) {
    try {
        const result = await productApi.getDetail(id);
        const item = result.data;

        document.getElementById('productId').value = item.id;
        document.getElementById('name').value = item.name;
        document.getElementById('category').value = item.category;
        document.getElementById('price').value = item.price;
        document.getElementById('stock').value = item.stock;
        document.getElementById('specs').value = item.specs || '';
        document.getElementById('description').value = item.description || '';
        document.getElementById('status').value = item.status;
        document.getElementById('imageUrl').value = item.imageUrl || '';

        if (item.imageUrl) {
            document.getElementById('imagePreview').src = item.imageUrl;
            document.getElementById('imagePreview').style.display = 'block';
            document.getElementById('uploadPlaceholder').style.display = 'none';
        }

        document.getElementById('modalTitle').textContent = '编辑商品';
        productModal.show();
    } catch (error) {
        alert('加载详情失败: ' + error.message);
    }
}

function previewImage(input) {
    if (input.files && input.files[0]) {
        const file = input.files[0];

        if (!file.type.startsWith('image/')) {
            alert('请选择图片文件');
            return;
        }

        if (file.size > 10 * 1024 * 1024) {
            alert('图片大小不能超过10MB');
            return;
        }

        const reader = new FileReader();
        reader.onload = function(e) {
            document.getElementById('imagePreview').src = e.target.result;
            document.getElementById('imagePreview').style.display = 'block';
            document.getElementById('uploadPlaceholder').style.display = 'none';
        };
        reader.readAsDataURL(file);

        uploadImage(file);
    }
}

async function uploadImage(file) {
    try {
        const result = await fileApi.upload(file, 'product');
        document.getElementById('imageUrl').value = result.data;
        alert('图片上传成功');
    } catch (error) {
        alert('图片上传失败: ' + error.message);
    }
}

async function saveProduct() {
    const form = document.getElementById('productForm');

    if (!form.checkValidity()) {
        form.reportValidity();
        return;
    }

    const id = document.getElementById('productId').value;
    const data = {
        name: document.getElementById('name').value,
        category: document.getElementById('category').value,
        price: parseFloat(document.getElementById('price').value),
        stock: parseInt(document.getElementById('stock').value),
        specs: document.getElementById('specs').value,
        description: document.getElementById('description').value,
        status: parseInt(document.getElementById('status').value),
        imageUrl: document.getElementById('imageUrl').value
    };

    try {
        if (id) {
            data.id = parseInt(id);
            await productApi.update(data);
            alert('更新成功');
        } else {
            await productApi.add(data);
            alert('添加成功');
        }
        productModal.hide();
        loadData();
    } catch (error) {
        alert('保存失败: ' + error.message);
    }
}

function deleteProduct(id) {
    currentDeleteId = id;
    deleteModal.show();
}

async function confirmDelete() {
    if (!currentDeleteId) return;

    try {
        await productApi.delete(currentDeleteId);
        alert('删除成功');
        deleteModal.hide();
        loadData();
    } catch (error) {
        alert('删除失败: ' + error.message);
    } finally {
        currentDeleteId = null;
    }
}