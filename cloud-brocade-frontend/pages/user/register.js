const api = require('../../utils/api.js');

Page({
  data: {
    username: '',
    password: '',
    confirmPassword: '',
    nickname: ''
  },

  onUsernameInput(e) { this.setData({ username: e.detail.value }); },
  onPasswordInput(e) { this.setData({ password: e.detail.value }); },
  onConfirmPasswordInput(e) { this.setData({ confirmPassword: e.detail.value }); },
  onNicknameInput(e) { this.setData({ nickname: e.detail.value }); },

  onRegister() {
    if (!this.data.username) {
      wx.showToast({ title: '请输入用户名', icon: 'none' });
      return;
    }
    if (!this.data.password) {
      wx.showToast({ title: '请输入密码', icon: 'none' });
      return;
    }
    if (this.data.password !== this.data.confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '注册中...' });

    api.user.register({
      username: this.data.username,
      password: this.data.password,
      nickname: this.data.nickname
    }).then(res => {
      wx.hideLoading();
      wx.showToast({ title: '注册成功，请登录', icon: 'success' });
      setTimeout(() => {
        wx.navigateBack();
      }, 1500);
    }).catch(() => {
      wx.hideLoading();
    });
  }
});