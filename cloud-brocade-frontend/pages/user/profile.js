const app = require('../../utils/app.js');

Page({
  data: {
    profileList: [],
    loading: true,
    userInfo: null
  },

  onLoad() {
    this.checkLoginAndLoad();
  },

  onShow() {
    this.loadProfileList();
  },

  checkLoginAndLoad() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({ userInfo: JSON.parse(userInfo) });
      this.loadProfileList();
    } else {
      this.setData({ loading: false });
    }
  },

  async loadProfileList() {
    if (!this.data.userInfo) return;

    this.setData({ loading: true });
    try {
      const res = await app.request({
        url: '/user/profile/list?userId=' + this.data.userInfo.id,
        method: 'GET'
      });

      if (res.code === 200) {
        this.setData({ profileList: res.data || [] });
      }
    } catch (error) {
      console.error('加载失败:', error);
    } finally {
      this.setData({ loading: false });
    }
  },

  onAddProfile() {
    wx.navigateTo({ url: '/pages/user/profileEdit' });
  },

  onEditProfile(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({ url: '/pages/user/profileEdit?id=' + id });
  },

  onDeleteProfile(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '提示',
      content: '确定要删除该个人信息吗？',
      success: async (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '删除中...' });
          try {
            const result = await app.request({
              url: '/user/profile/' + id + '?userId=' + this.data.userInfo.id,
              method: 'DELETE'
            });
            wx.hideLoading();
            if (result.code === 200) {
              this.loadProfileList();
              wx.showToast({ title: '删除成功', icon: 'success' });
            } else {
              wx.showToast({ title: result.message || '删除失败', icon: 'none' });
            }
          } catch (error) {
            wx.hideLoading();
            wx.showToast({ title: '删除失败', icon: 'none' });
          }
        }
      }
    });
  },

  onSetDefault(e) {
    const id = e.currentTarget.dataset.id;
    app.request({
      url: '/user/profile/default/' + id + '?userId=' + this.data.userInfo.id,
      method: 'PUT'
    }).then(res => {
      if (res.code === 200) {
        this.loadProfileList();
        wx.showToast({ title: '设置成功', icon: 'success' });
      }
    });
  }
});
