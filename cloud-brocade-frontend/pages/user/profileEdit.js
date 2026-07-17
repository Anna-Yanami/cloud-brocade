const app = require('../../utils/app.js');

Page({
  data: {
    profileId: null,
    isEdit: false,
    userInfo: null,

    // 表单数据
    name: '',
    phone: '',
    idCard: '',
    address: '',
    isDefault: false
  },

  onLoad(options) {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({ userInfo: JSON.parse(userInfo) });
    }

    if (options.id) {
      this.setData({ profileId: parseInt(options.id), isEdit: true });
      this.loadProfile(parseInt(options.id));
    }
  },

  async loadProfile(id) {
    try {
      const res = await app.request({
        url: '/user/profile/' + id + '?userId=' + this.data.userInfo.id,
        method: 'GET'
      });

      if (res.code === 200 && res.data) {
        this.setData({
          name: res.data.name || '',
          phone: res.data.phone || '',
          idCard: res.data.idCard || '',
          address: res.data.address || '',
          isDefault: res.data.isDefault === 1
        });
      }
    } catch (error) {
      console.error('加载失败:', error);
    }
  },

  onNameInput(e) {
    this.setData({ name: e.detail.value });
  },

  onPhoneInput(e) {
    this.setData({ phone: e.detail.value });
  },

  onIdCardInput(e) {
    this.setData({ idCard: e.detail.value });
  },

  onAddressInput(e) {
    this.setData({ address: e.detail.value });
  },

  onDefaultChange(e) {
    this.setData({ isDefault: e.detail.value });
  },

  async onSubmit() {
    const { name, phone, idCard, address, isDefault, userInfo, profileId, isEdit } = this.data;

    // 表单验证
    if (!name.trim()) {
      wx.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }

    if (!phone.trim()) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }

    if (!/^1[3-9]\d{9}$/.test(phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' });
      return;
    }

    if (idCard && !/^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(idCard)) {
      wx.showToast({ title: '身份证号格式不正确', icon: 'none' });
      return;
    }

    const data = {
      userId: userInfo.id,
      name: name.trim(),
      phone: phone.trim(),
      idCard: idCard.trim() || null,
      address: address.trim() || null,
      isDefault: isDefault ? 1 : 0
    };

    if (isEdit) {
      data.id = profileId;
    }

    wx.showLoading({ title: '保存中...' });

    try {
      const res = await app.request({
        url: '/user/profile',
        method: isEdit ? 'PUT' : 'POST',
        data: data
      });

      wx.hideLoading();

      if (res.code === 200) {
        wx.showToast({ title: '保存成功', icon: 'success' });
        setTimeout(() => {
          wx.navigateBack();
        }, 1500);
      } else {
        wx.showToast({ title: res.message || '保存失败', icon: 'none' });
      }
    } catch (error) {
      wx.hideLoading();
      wx.showToast({ title: '保存失败', icon: 'none' });
    }
  }
});
