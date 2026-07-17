const app = require('../../utils/app.js');

Page({
  data: {
    orderItems: [],
    totalPrice: 0,
    orders: [],
    showPayment: false,
    showSuccess: false,
    successOrder: null,
    currentOrder: null,
    paymentQrUrl: 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/payment/a8bdfa6948d541bb9a4d2671d105bfc2.jpg',
    isLoggedIn: false,
    userInfo: null,
    loading: false
  },

  onLoad() {
    this.checkLoginStatus();
  },

  onShow() {
    // 如果显示成功页面，不重新加载数据
    if (this.data.showSuccess) return;
    this.checkLoginStatus();
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    if (token && userInfo) {
      const user = JSON.parse(userInfo);
      this.setData({
        isLoggedIn: true,
        userInfo: user
      });
      this.loadCheckoutItems();
      this.loadOrders();
    } else {
      this.setData({
        isLoggedIn: false,
        userInfo: null,
        orders: [],
        orderItems: []
      });
    }
  },

  // 加载待结算商品
  loadCheckoutItems() {
    const checkoutItems = wx.getStorageSync('checkoutItems') || [];
    if (checkoutItems.length > 0) {
      let total = 0;
      checkoutItems.forEach(item => {
        total += item.price * item.quantity;
      });
      this.setData({
        orderItems: checkoutItems,
        totalPrice: total.toFixed(2)
      });
    }
  },

  // 加载历史订单（从后端获取）
  async loadOrders() {
    if (!this.data.userInfo || !this.data.userInfo.id) {
      return;
    }

    this.setData({ loading: true });
    try {
      const res = await app.request({
        url: '/order/list/' + this.data.userInfo.id,
        method: 'GET'
      });

      if (res.code === 200 && res.data) {
        // 转换订单状态显示
        const orders = res.data.map(order => {
          return {
            ...order,
            statusText: this.getStatusText(order.status),
            statusClass: this.getStatusClass(order.status)
          };
        });
        this.setData({ orders });
      }
    } catch (error) {
      console.error('加载订单失败:', error);
      // 如果后端请求失败，尝试从本地加载
      const localOrders = wx.getStorageSync('orders') || [];
      this.setData({ orders: localOrders });
    } finally {
      this.setData({ loading: false });
    }
  },

  // 获取状态文本
  getStatusText(status) {
    const statusMap = {
      'pending': '待支付',
      'paid': '已支付',
      'shipped': '已发货',
      'completed': '已完成',
      'cancelled': '已取消'
    };
    return statusMap[status] || status;
  },

  // 获取状态样式类
  getStatusClass(status) {
    const classMap = {
      'pending': 'pending',
      'paid': 'paid',
      'shipped': 'shipped',
      'completed': 'completed',
      'cancelled': 'cancelled'
    };
    return classMap[status] || '';
  },

  // 提交订单（调用后端API）
  async onSubmitOrder() {
    if (this.data.orderItems.length === 0) {
      wx.showToast({ title: '没有要结算的商品', icon: 'none' });
      return;
    }

    if (!this.data.isLoggedIn || !this.data.userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '提交中...' });

    try {
      // 构建订单数据
      const orderData = {
        userId: this.data.userInfo.id,
        totalAmount: parseFloat(this.data.totalPrice),
        orderItems: this.data.orderItems.map(item => ({
          productId: item.id,
          productName: item.name,
          productImage: item.imageUrl || item.image,
          price: item.price,
          quantity: item.quantity,
          subtotal: item.price * item.quantity
        }))
      };

      const res = await app.request({
        url: '/order/create',
        method: 'POST',
        data: orderData
      });

      wx.hideLoading();

      if (res.code === 200) {
        // 创建订单成功
        const order = res.data;
        order.statusText = this.getStatusText(order.status);
        order.statusClass = this.getStatusClass(order.status);

        // 清除已结算的购物车商品
        let cart = wx.getStorageSync('cart') || [];
        const checkoutIds = this.data.orderItems.map(item => item.id);
        cart = cart.filter(item => !checkoutIds.includes(item.id));
        wx.setStorageSync('cart', cart);
        wx.removeStorageSync('checkoutItems');

        // 显示支付弹窗
        this.setData({
          showPayment: true,
          currentOrder: order,
          orderItems: []
        });

        // 刷新订单列表
        this.loadOrders();
      }
    } catch (error) {
      wx.hideLoading();
      console.error('创建订单失败:', error);
      wx.showToast({ title: '订单创建失败', icon: 'none' });
    }
  },

  // 关闭支付弹窗
  onClosePayment() {
    this.setData({ showPayment: false });
  },

  // 完成支付（调用后端API）
  async onPaymentComplete() {
    if (!this.data.currentOrder) return;

    wx.showLoading({ title: '支付中...' });

    try {
      const res = await app.request({
        url: '/order/pay/' + this.data.currentOrder.id,
        method: 'PUT'
      });

      wx.hideLoading();

      if (res.code === 200) {
        // 更新本地订单状态
        let orders = this.data.orders;
        const orderIndex = orders.findIndex(o => o.id === this.data.currentOrder.id);
        if (orderIndex > -1) {
          orders[orderIndex].status = 'paid';
          orders[orderIndex].statusText = '已支付';
          orders[orderIndex].statusClass = 'paid';
          orders[orderIndex].payTime = this.formatTime(new Date());
        }

        // 显示成功页面
        this.setData({
          showPayment: false,
          showSuccess: true,
          successOrder: orders[orderIndex] || this.data.currentOrder,
          orders: orders,
          currentOrder: null
        });
      }
    } catch (error) {
      wx.hideLoading();
      console.error('支付失败:', error);
      wx.showToast({ title: '支付失败', icon: 'none' });
    }
  },

  // 返回商场
  onBackToMall() {
    wx.switchTab({ url: '/pages/product/product' });
  },

  // 查看订单
  onViewOrder() {
    this.setData({ showSuccess: false });
    this.loadOrders();
  },

  // 继续支付（待支付订单）
  onContinuePay(e) {
    const orderId = e.currentTarget.dataset.id;
    const order = this.data.orders.find(o => o.id === orderId);
    if (order) {
      this.setData({
        showPayment: true,
        currentOrder: order
      });
    }
  },

  // 取消订单（调用后端API）
  async onCancelOrder(e) {
    const orderId = e.currentTarget.dataset.id;

    wx.showModal({
      title: '提示',
      content: '确定要取消该订单吗？',
      success: async (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '取消中...' });

          try {
            const result = await app.request({
              url: '/order/cancel/' + orderId,
              method: 'PUT'
            });

            wx.hideLoading();

            if (result.code === 200) {
              // 更新本地订单状态
              let orders = this.data.orders;
              const index = orders.findIndex(o => o.id === orderId);
              if (index > -1) {
                orders[index].status = 'cancelled';
                orders[index].statusText = '已取消';
                orders[index].statusClass = 'cancelled';
                this.setData({ orders });
              }
              wx.showToast({ title: '订单已取消', icon: 'success' });
            }
          } catch (error) {
            wx.hideLoading();
            console.error('取消订单失败:', error);
            wx.showToast({ title: '取消失败', icon: 'none' });
          }
        }
      }
    });
  },

  // 格式化时间
  formatTime(date) {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hour = date.getHours().toString().padStart(2, '0');
    const minute = date.getMinutes().toString().padStart(2, '0');
    return `${year}-${month}-${day} ${hour}:${minute}`;
  },

  // 去登录
  goToLogin() {
    wx.navigateTo({ url: '/pages/user/login' });
  }
});
