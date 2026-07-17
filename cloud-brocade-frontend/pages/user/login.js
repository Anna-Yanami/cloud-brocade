const api = require('../../utils/api.js');

Page({
  data: {
    username: '',
    password: ''
  },

  onUsernameInput(e) {
    this.setData({ username: e.detail.value });
  },

  onPasswordInput(e) {
    this.setData({ password: e.detail.value });
  },

  onLogin() {
    if (!this.data.username) {
      wx.showToast({ title: '请输入用户名', icon: 'none' });
      return;
    }
    if (!this.data.password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '登录中...' });

    api.user.login(this.data.username, this.data.password)
      .then(res => {
        wx.hideLoading();
        wx.setStorageSync('token', 'Bearer ' + res.data.id);
        wx.setStorageSync('userInfo', JSON.stringify(res.data));
        wx.showToast({ title: '登录成功', icon: 'success' });
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      })
      .catch(() => {
        wx.hideLoading();
      });
  },

  onRegister() {
    wx.navigateTo({ url: '/pages/user/register' });
  }
});