// 云锦图鉴管理
let brocadeModal, deleteModal;
let currentDeleteId = null;
let allData = [];

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    if (!checkAuth()) return;

    brocadeModal = new bootstrap.Modal(document.getElementById('brocadeModal'));
    deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));

    // 加载数据
    loadData();

    // 绑定搜索事件
    document.getElementById('searchInput').addEventListener('input', debounce(filterData, 300));
    document.getElementById('categoryFilter').addEventListener('change', filterData);

    // 删除确认按钮
    document.getElementById('confirmDelete').addEventListener('click', confirmDelete);
});

// 防抖函数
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

// 加载数据
async function loadData() {
    try {
        showLoading();
        const category = document.getElementById('categoryFilter').value;
        const result = await brocadeApi.getList(category);
        allData = result.data || [];
        renderTable(allData);
    } catch (error) {
        console.error('加载数据失败:', error);
        alert('加载数据失败: ' + error.message);
    } finally {
        hideLoading();
    }
}

// 渲染表格
function renderTable(data) {
    const tbody = document.getElementById('dataTable');

    if (data.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-5">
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
            <td>
                <strong>${item.name}</strong>
            </td>
            <td>
                <span class="badge bg-primary">${item.category}</span>
            </td>
            <td>
                ${item.tags ? item.tags.split(',').map(tag => `<span class="badge badge-soft-primary me-1">${tag}</span>`).join('') : '-'}
            </td>
            <td>
                <span class="${item.status === 1 ? 'badge bg-success' : 'badge bg-secondary'}">
                    ${item.status === 1 ? '启用' : '禁用'}
                </span>
            </td>
            <td>
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editBrocade(${item.id})">
                    <i class="bi bi-pencil"></i>
                </button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteBrocade(${item.id})">
                    <i class="bi bi-trash"></i>
                </button>
            </td>
        </tr>
    `).join('');
}

// 筛选数据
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

// 显示添加模态框
function showAddModal() {
    document.getElementById('brocadeForm').reset();
    document.getElementById('brocadeId').value = '';
    document.getElementById('modalTitle').textContent = '添加图鉴';
    document.getElementById('imagePreview').style.display = 'none';
    document.getElementById('uploadPlaceholder').style.display = 'block';
    brocadeModal.show();
}

// 编辑图鉴
async function editBrocade(id) {
    try {
        showLoading();
        const result = await brocadeApi.getDetail(id);
        const item = result.data;

        document.getElementById('brocadeId').value = item.id;
        document.getElementById('name').value = item.name;
        document.getElementById('category').value = item.category;
        document.getElementById('tags').value = item.tags || '';
        document.getElementById('description').value = item.description || '';
        document.getElementById('culturalMeaning').value = item.culturalMeaning || '';
        document.getElementById('status').value = item.status;
        document.getElementById('imageUrl').value = item.imageUrl || '';

        if (item.imageUrl) {
            document.getElementById('imagePreview').src = item.imageUrl;
            document.getElementById('imagePreview').style.display = 'block';
            document.getElementById('uploadPlaceholder').style.display = 'none';
        } else {
            document.getElementById('imagePreview').style.display = 'none';
            document.getElementById('uploadPlaceholder').style.display = 'block';
        }

        document.getElementById('modalTitle').textContent = '编辑图鉴';
        brocadeModal.show();
    } catch (error) {
        alert('加载详情失败: ' + error.message);
    } finally {
        hideLoading();
    }
}

// 预览图片
function previewImage(input) {
    if (input.files && input.files[0]) {
        const file = input.files[0];

        // 验证文件类型
        if (!file.type.startsWith('image/')) {
            alert('请选择图片文件');
            return;
        }

        // 验证文件大小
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

        // 自动上传
        uploadImage(file);
    }
}

// 上传图片
async function uploadImage(file) {
    try {
        showLoading();
        const result = await fileApi.upload(file, 'brocade');
        document.getElementById('imageUrl').value = result.data;
        alert('图片上传成功');
    } catch (error) {
        alert('图片上传失败: ' + error.message);
    } finally {
        hideLoading();
    }
}

// 保存图鉴
async function saveBrocade() {
    const form = document.getElementById('brocadeForm');

    // 验证表单
    if (!form.checkValidity()) {
        form.reportValidity();
        return;
    }

    const id = document.getElementById('brocadeId').value;
    const data = {
        name: document.getElementById('name').value,
        category: document.getElementById('category').value,
        tags: document.getElementById('tags').value,
        description: document.getElementById('description').value,
        culturalMeaning: document.getElementById('culturalMeaning').value,
        status: parseInt(document.getElementById('status').value),
        imageUrl: document.getElementById('imageUrl').value
    };

    try {
        showLoading();
        if (id) {
            data.id = parseInt(id);
            await brocadeApi.update(data);
            alert('更新成功');
        } else {
            await brocadeApi.add(data);
            alert('添加成功');
        }
        brocadeModal.hide();
        loadData();
    } catch (error) {
        alert('保存失败: ' + error.message);
    } finally {
        hideLoading();
    }
}

// 删除图鉴
function deleteBrocade(id) {
    currentDeleteId = id;
    deleteModal.show();
}

// 确认删除
async function confirmDelete() {
    if (!currentDeleteId) return;

    try {
        showLoading();
        await brocadeApi.delete(currentDeleteId);
        alert('删除成功');
        deleteModal.hide();
        loadData();
    } catch (error) {
        alert('删除失败: ' + error.message);
    } finally {
        hideLoading();
        currentDeleteId = null;
    }
}

// 显示加载
function showLoading() {
    // 可以添加全局loading动画
}

// 隐藏加载
function hideLoading() {
    // 可以隐藏全局loading动画
}