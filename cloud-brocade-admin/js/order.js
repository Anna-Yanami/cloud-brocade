// 订单管理页面脚本

// 全局变量
let allOrders = [];
let currentOrderId = null;

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    // 检查登录状态
    checkAuth();

    // 加载数据
    loadData();

    // 绑定事件
    bindEvents();
});

// 绑定事件
function bindEvents() {
    // 搜索框回车事件
    document.getElementById('searchInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            loadData();
        }
    });

    // 状态筛选变化事件
    document.getElementById('statusFilter').addEventListener('change', function() {
        loadData();
    });

    // 确认发货按钮
    document.getElementById('confirmShip').addEventListener('click', function() {
        shipOrder(currentOrderId);
    });

    // 确认删除按钮
    document.getElementById('confirmDelete').addEventListener('click', function() {
        deleteOrder(currentOrderId);
    });
}

// 加载数据
async function loadData() {
    try {
        showLoading();
        const res = await orderApi.getList();
        allOrders = res.data || [];
        updateStatistics();
        renderTable();
    } catch (error) {
        console.error('加载数据失败:', error);
        showToast('加载数据失败: ' + error.message, 'danger');
    } finally {
        hideLoading();
    }
}

// 更新统计数据
function updateStatistics() {
    let total = 0, pending = 0, paid = 0, cancelled = 0;

    allOrders.forEach(order => {
        total++;
        switch(order.status) {
            case 'pending': pending++; break;
            case 'paid': paid++; break;
            case 'cancelled': cancelled++; break;
        }
    });

    document.getElementById('totalCount').textContent = total;
    document.getElementById('pendingCount').textContent = pending;
    document.getElementById('paidCount').textContent = paid;
    document.getElementById('cancelledCount').textContent = cancelled;
}

// 渲染表格
function renderTable() {
    const tbody = document.getElementById('dataTable');
    const searchText = document.getElementById('searchInput').value.toLowerCase();
    const statusFilter = document.getElementById('statusFilter').value;

    // 筛选数据
    let filteredOrders = allOrders.filter(order => {
        const matchSearch = !searchText || order.orderNo.toLowerCase().includes(searchText);
        const matchStatus = !statusFilter || order.status === statusFilter;
        return matchSearch && matchStatus;
    });

    if (filteredOrders.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center py-5">
                    <i class="bi bi-inbox text-muted" style="font-size: 48px;"></i>
                    <p class="text-muted mt-2 mb-0">暂无订单数据</p>
                </td>
            </tr>
        `;
        return;
    }

    tbody.innerHTML = filteredOrders.map(order => {
        const statusInfo = getStatusInfo(order.status);
        const itemsPreview = order.orderItems ? order.orderItems.map(item =>
            `${item.productName} x${item.quantity}`
        ).join(', ') : '-';

        return `
            <tr>
                <td><code>${order.orderNo}</code></td>
                <td>${order.userNickname || '用户' + order.userId}</td>
                <td>
                    <small class="text-muted">${itemsPreview.substring(0, 30)}${itemsPreview.length > 30 ? '...' : ''}</small>
                </td>
                <td><span class="text-danger fw-bold">¥${order.totalAmount}</span></td>
                <td><span class="badge ${statusInfo.class}">${statusInfo.text}</span></td>
                <td><small>${formatTime(order.createTime)}</small></td>
                <td>
                    <div class="btn-group btn-group-sm">
                        <button class="btn btn-outline-primary" onclick="showDetail(${order.id})" title="查看详情">
                            <i class="bi bi-eye"></i>
                        </button>
                        ${order.status === 'paid' ? `
                            <button class="btn btn-outline-success" onclick="showShipModal(${order.id}, '${order.orderNo}')" title="发货">
                                <i class="bi bi-truck"></i>
                            </button>
                        ` : ''}
                        ${order.status === 'pending' ? `
                            <button class="btn btn-outline-warning" onclick="cancelOrder(${order.id})" title="取消订单">
                                <i class="bi bi-x-circle"></i>
                            </button>
                        ` : ''}
                        <button class="btn btn-outline-danger" onclick="showDeleteModal(${order.id})" title="删除">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

// 获取状态信息
function getStatusInfo(status) {
    const statusMap = {
        'pending': { text: '待支付', class: 'bg-warning' },
        'paid': { text: '已支付', class: 'bg-success' },
        'shipped': { text: '已发货', class: 'bg-info' },
        'completed': { text: '已完成', class: 'bg-primary' },
        'cancelled': { text: '已取消', class: 'bg-secondary' }
    };
    return statusMap[status] || { text: status, class: 'bg-secondary' };
}

// 格式化时间
function formatTime(timeStr) {
    if (!timeStr) return '-';
    const date = new Date(timeStr);
    return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    });
}

// 显示订单详情
async function showDetail(id) {
    try {
        const res = await orderApi.getDetail(id);
        const order = res.data;

        if (!order) {
            showToast('订单不存在', 'danger');
            return;
        }

        const statusInfo = getStatusInfo(order.status);

        // 填充详情
        document.getElementById('detailOrderNo').textContent = order.orderNo;
        document.getElementById('detailUser').textContent = order.userNickname || '用户' + order.userId;
        document.getElementById('detailCreateTime').textContent = formatTime(order.createTime);
        document.getElementById('detailAmount').textContent = '¥' + order.totalAmount;
        document.getElementById('detailStatus').innerHTML = `<span class="badge ${statusInfo.class}">${statusInfo.text}</span>`;
        document.getElementById('detailReceiver').textContent =
            (order.receiverName || '-') + ' ' + (order.receiverPhone || '');

        // 渲染订单项
        const itemsTable = document.getElementById('orderItemsTable');
        if (order.orderItems && order.orderItems.length > 0) {
            itemsTable.innerHTML = order.orderItems.map(item => `
                <tr>
                    <td>
                        <div class="d-flex align-items-center">
                            <img src="${item.productImage || '/assets/images/default.png'}"
                                 style="width: 50px; height: 50px; object-fit: cover; border-radius: 5px;"
                                 class="me-2">
                            <span>${item.productName}</span>
                        </div>
                    </td>
                    <td>¥${item.price}</td>
                    <td>${item.quantity}</td>
                    <td class="text-danger">¥${item.subtotal}</td>
                </tr>
            `).join('');
        } else {
            itemsTable.innerHTML = '<tr><td colspan="4" class="text-center text-muted">无商品信息</td></tr>';
        }

        // 显示模态框
        new bootstrap.Modal(document.getElementById('orderModal')).show();
    } catch (error) {
        console.error('获取订单详情失败:', error);
        showToast('获取订单详情失败', 'danger');
    }
}

// 显示发货确认框
function showShipModal(id, orderNo) {
    currentOrderId = id;
    document.getElementById('shipOrderNo').textContent = orderNo;
    new bootstrap.Modal(document.getElementById('shipModal')).show();
}

// 发货
async function shipOrder(id) {
    try {
        await orderApi.ship(id);
        showToast('发货成功', 'success');
        bootstrap.Modal.getInstance(document.getElementById('shipModal')).hide();
        loadData();
    } catch (error) {
        console.error('发货失败:', error);
        showToast('发货失败: ' + error.message, 'danger');
    }
}

// 取消订单
async function cancelOrder(id) {
    if (!confirm('确定要取消此订单吗？')) return;

    try {
        await orderApi.cancel(id);
        showToast('订单已取消', 'success');
        loadData();
    } catch (error) {
        console.error('取消订单失败:', error);
        showToast('取消订单失败: ' + error.message, 'danger');
    }
}

// 显示删除确认框
function showDeleteModal(id) {
    currentOrderId = id;
    new bootstrap.Modal(document.getElementById('deleteModal')).show();
}

// 删除订单
async function deleteOrder(id) {
    try {
        await orderApi.delete(id);
        showToast('删除成功', 'success');
        bootstrap.Modal.getInstance(document.getElementById('deleteModal')).hide();
        loadData();
    } catch (error) {
        console.error('删除失败:', error);
        showToast('删除失败: ' + error.message, 'danger');
    }
}

// 显示加载状态
function showLoading() {
    const tbody = document.getElementById('dataTable');
    tbody.innerHTML = `
        <tr>
            <td colspan="7" class="text-center py-5">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">加载中...</span>
                </div>
            </td>
        </tr>
    `;
}

// 隐藏加载状态
function hideLoading() {
    // 加载状态会在renderTable中被替换
}

// 显示提示消息
function showToast(message, type = 'info') {
    // 创建toast元素
    const toastHtml = `
        <div class="toast align-items-center text-white bg-${type} border-0" role="alert">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `;

    // 获取或创建toast容器
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container position-fixed top-0 end-0 p-3';
        document.body.appendChild(container);
    }

    container.innerHTML = toastHtml;
    const toast = new bootstrap.Toast(container.querySelector('.toast'));
    toast.show();
}
