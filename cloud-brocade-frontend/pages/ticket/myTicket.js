const app = require('../../utils/app.js');

Page({
  data: {
    orders: [],
    filteredOrders: [],
    currentTab: 'all',
    isLoggedIn: false,
    userInfo: null,
    loading: false,
    showPayment: false,
    currentOrder: null,
    paymentQrUrl: 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/payment/a8bdfa6948d541bb9a4d2671d105bfc2.jpg',
    showSuccess: false,
    successOrder: null
  },

  onLoad(options) {
    this.checkLoginStatus();

    // 如果是从下单页跳转过来显示支付
    if (options.showPay === '1' && options.orderId) {
      this.setData({ showPayment: true, currentOrder: { id: parseInt(options.orderId) } });
    }
  },

  onShow() {
    if (this.data.showSuccess) return;
    this.checkLoginStatus();
    if (this.data.isLoggedIn) {
      this.loadOrders();
    }
  },

  checkLoginStatus() {
    const token = wx.getStorageSync('token');
    const userInfo = wx.getStorageSync('userInfo');
    if (token && userInfo) {
      this.setData({
        isLoggedIn: true,
        userInfo: JSON.parse(userInfo)
      });
    } else {
      this.setData({
        isLoggedIn: false,
        userInfo: null,
        orders: [],
        filteredOrders: []
      });
    }
  },

  async loadOrders() {
    if (!this.data.userInfo) return;

    this.setData({ loading: true });
    try {
      const res = await app.request({
        url: '/ticket/order/my/' + this.data.userInfo.id,
        method: 'GET'
      });

      if (res.code === 200) {
        const orders = (res.data || []).map(order => ({
          ...order,
          statusClass: this.getStatusClass(order.status)
        }));
        this.setData({ orders });
        this.updateFilteredOrders();
      }
    } catch (error) {
      console.error('加载订单失败:', error);
    } finally {
      this.setData({ loading: false });
    }
  },

  getStatusClass(status) {
    const classMap = {
      'pending': 'pending',
      'paid': 'paid',
      'cancelled': 'cancelled',
      'refunded': 'refunded'
    };
    return classMap[status] || '';
  },

  onTabChange(e) {
    const tab = e.currentTarget.dataset.tab;
    this.setData({ currentTab: tab });
    this.updateFilteredOrders();
  },

  updateFilteredOrders() {
    const { orders, currentTab } = this.data;
    let filteredOrders = orders;
    if (currentTab !== 'all') {
      filteredOrders = orders.filter(o => o.status === currentTab);
    }
    this.setData({ filteredOrders });
  },

  onClosePayment() {
    this.setData({ showPayment: false });
    this.loadOrders();
  },

  async onPaymentComplete() {
    if (!this.data.currentOrder) return;

    wx.showLoading({ title: '支付中...' });

    try {
      const res = await app.request({
        url: '/ticket/order/pay/' + this.data.currentOrder.id,
        method: 'PUT'
      });

      wx.hideLoading();

      if (res.code === 200) {
        // 更新订单状态
        const orders = this.data.orders.map(o => {
          if (o.id === this.data.currentOrder.id) {
            return { ...o, status: 'paid', statusText: '已支付', statusClass: 'paid' };
          }
          return o;
        });

        const paidOrder = orders.find(o => o.id === this.data.currentOrder.id);

        this.setData({
          showPayment: false,
          showSuccess: true,
          successOrder: paidOrder,
          orders
        });
        this.updateFilteredOrders();
      }
    } catch (error) {
      wx.hideLoading();
      wx.showToast({ title: '支付失败', icon: 'none' });
    }
  },

  onViewSuccessOrder() {
    this.setData({ showSuccess: false });
    this.loadOrders();
  },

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
              url: '/ticket/order/cancel/' + orderId,
              method: 'PUT'
            });

            wx.hideLoading();

            if (result.code === 200) {
              const orders = this.data.orders.map(o => {
                if (o.id === orderId) {
                  return { ...o, status: 'cancelled', statusText: '已取消', statusClass: 'cancelled' };
                }
                return o;
              });
              this.setData({ orders });
              this.updateFilteredOrders();
              wx.showToast({ title: '订单已取消', icon: 'success' });
            }
          } catch (error) {
            wx.hideLoading();
            wx.showToast({ title: '取消失败', icon: 'none' });
          }
        }
      }
    });
  },

  goToLogin() {
    wx.navigateTo({ url: '/pages/user/login' });
  }
});
