const api = require('../../utils/api.js');

Page({
  data: {
    userInfo: null,
    isLoggedIn: false,
    menuItems: [
      { id: 'orders', icon: '/assets/icons/my-order.png', text: '我的订单' },
      { id: 'creative', icon: '/assets/icons/my-creative.png', text: '我的文创' },
      { id: 'tickets', icon: '/assets/icons/vr-order.png', text: '票务订单' },
      { id: 'profile', icon: '/assets/icons/account.png', text: '个人信息' },
      { id: 'favorites', icon: '/assets/icons/my-fav.png', text: '我的收藏' },
      { id: 'other', icon: '/assets/icons/other.png', text: '其他' }
    ]
  },

  onLoad() {
    this.checkLoginStatus();
  },

  onShow() {
    this.checkLoginStatus();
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
        userInfo: null
      });
    }
  },

  onLogin() {
    wx.navigateTo({ url: '/pages/user/login' });
  },

  onRegister() {
    wx.navigateTo({ url: '/pages/user/register' });
  },

  onMenuTap(e) {
    const id = e.currentTarget.dataset.id;
    if (!this.data.isLoggedIn) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    switch(id) {
      case 'orders':
        wx.navigateTo({ url: '/pages/order/order' });
        break;
      case 'tickets':
        wx.navigateTo({ url: '/pages/ticket/myTicket' });
        break;
      case 'profile':
        wx.navigateTo({ url: '/pages/user/profile' });
        break;
      case 'favorites':
        wx.showToast({ title: '功能开发中', icon: 'none' });
        break;
      default:
        wx.showToast({ title: '功能开发中', icon: 'none' });
    }
  },

  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          this.setData({
            isLoggedIn: false,
            userInfo: null
          });
          wx.showToast({ title: '已退出登录', icon: 'success' });
        }
      }
    });
  }
});
