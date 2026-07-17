// API 请求封装
const API_BASE_URL = CONFIG.API_BASE_URL;

// 获取token
function getToken() {
    return localStorage.getItem('token') || '';
}

// 通用请求方法
async function request(url, options = {}) {
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': getToken()
        }
    };

    const response = await fetch(API_BASE_URL + url, {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers
        }
    });

    const data = await response.json();

    if (data.code !== 200) {
        throw new Error(data.message || '请求失败');
    }

    return data;
}

// 用户相关API
const userApi = {
    // 登录
    login: (username, password) => request('/user/login', {
        method: 'POST',
        body: JSON.stringify({ username, password })
    }),

    // 获取用户信息
    getInfo: (id) => request(`/user/${id}`),

    // 更新用户信息
    update: (userInfo) => request('/user/update', {
        method: 'PUT',
        body: JSON.stringify(userInfo)
    })
};

// 云锦图鉴API
const brocadeApi = {
    // 获取列表
    getList: (category, tag) => request(`/brocade/list?${category ? 'category=' + category : ''}${tag ? '&tag=' + tag : ''}`),

    // 获取详情
    getDetail: (id) => request(`/brocade/${id}`),

    // 添加
    add: (data) => request('/brocade/add', {
        method: 'POST',
        body: JSON.stringify(data)
    }),

    // 更新
    update: (data) => request('/brocade/update', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    // 删除
    delete: (id) => request(`/brocade/${id}`, {
        method: 'DELETE'
    })
};

// 商品API
const productApi = {
    // 获取列表
    getList: (category) => request(`/product/list?${category ? 'category=' + category : ''}`),

    // 获取详情
    getDetail: (id) => request(`/product/${id}`),

    // 添加
    add: (data) => request('/product/add', {
        method: 'POST',
        body: JSON.stringify(data)
    }),

    // 更新
    update: (data) => request('/product/update', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    // 删除
    delete: (id) => request(`/product/${id}`, {
        method: 'DELETE'
    })
};

// 文章API
const articleApi = {
    // 获取列表
    getList: (category) => request(`/article/list?${category ? 'category=' + category : ''}`),

    // 获取详情
    getDetail: (id) => request(`/article/${id}`),

    // 添加
    add: (data) => request('/article/add', {
        method: 'POST',
        body: JSON.stringify(data)
    }),

    // 更新
    update: (data) => request('/article/update', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    // 删除
    delete: (id) => request(`/article/${id}`, {
        method: 'DELETE'
    })
};

// 文件上传API
const fileApi = {
    // 上传文件
    upload: async (file, dir = 'images') => {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('dir', dir);

        const response = await fetch(API_BASE_URL + '/file/upload', {
            method: 'POST',
            headers: {
                'Authorization': getToken()
            },
            body: formData
        });

        const data = await response.json();
        if (data.code !== 200) {
            throw new Error(data.message || '上传失败');
        }
        return data;
    },

    // 删除文件
    delete: (url) => request('/file/delete', {
        method: 'DELETE',
        body: JSON.stringify({ url })
    })
};

// 轮播图API
const bannerApi = {
    // 获取列表
    getList: () => request('/banner/list'),

    // 添加
    add: (data) => request('/banner/add', {
        method: 'POST',
        body: JSON.stringify(data)
    }),

    // 更新
    update: (data) => request('/banner/update', {
        method: 'PUT',
        body: JSON.stringify(data)
    }),

    // 删除
    delete: (id) => request(`/banner/${id}`, {
        method: 'DELETE'
    })
};

// 订单API
const orderApi = {
    // 获取所有订单列表
    getList: () => request('/order/all'),

    // 获取订单详情
    getDetail: (id) => request(`/order/detail/${id}`),

    // 更新订单状态
    updateStatus: (orderId, status) => request(`/order/status?orderId=${orderId}&status=${status}`, {
        method: 'PUT'
    }),

    // 发货
    ship: (orderId) => request(`/order/status?orderId=${orderId}&status=shipped`, {
        method: 'PUT'
    }),

    // 取消订单
    cancel: (orderId) => request(`/order/cancel/${orderId}`, {
        method: 'PUT'
    }),

    // 删除订单
    delete: (id) => request(`/order/${id}`, {
        method: 'DELETE'
    })
};

// 简化的登录函数（用于login.html）
async function login(username, password) {
    const response = await fetch(API_BASE_URL + '/user/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
    });
    return response.json();
}

// 检查登录状态
function checkAuth() {
    const token = localStorage.getItem('token');
    if (!token && !window.location.href.includes('login.html')) {
        window.location.href = 'login.html';
        return false;
    }
    return true;
}

// 退出登录
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('userInfo');
    window.location.href = 'login.html';
}