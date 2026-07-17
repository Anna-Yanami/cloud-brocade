const app = require('../../utils/app.js');

Page({
  data: {
    // 订单信息
    visitDate: '',
    sessionId: null,
    sessionName: '',
    ticketTypeId: null,
    ticketTypeName: '',
    quantity: 1,
    totalPrice: 0,

    // 表单数据
    visitorName: '',
    visitorPhone: '',
    visitorIdCard: '',
    agreed: false,

    // 用户信息
    userInfo: null,

    // 个人信息列表
    profileList: [],
    selectedProfileIndex: -1,
    showProfilePicker: false
  },

  onLoad(options) {
    // 获取订单信息
    this.setData({
      visitDate: options.visitDate,
      sessionId: parseInt(options.sessionId),
      sessionName: decodeURIComponent(options.sessionName),
      ticketTypeId: parseInt(options.ticketTypeId),
      ticketTypeName: decodeURIComponent(options.ticketTypeName),
      quantity: parseInt(options.quantity),
      totalPrice: parseFloat(options.totalPrice)
    });

    // 获取用户信息
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({ userInfo: JSON.parse(userInfo) });
      this.loadProfileList();
    }
  },

  async loadProfileList() {
    if (!this.data.userInfo) return;

    try {
      const res = await app.request({
        url: '/user/profile/list?userId=' + this.data.userInfo.id,
        method: 'GET'
      });

      if (res.code === 200) {
        this.setData({ profileList: res.data || [] });

        // 自动选择默认个人信息
        const defaultIndex = res.data.findIndex(p => p.isDefault === 1);
        if (defaultIndex >= 0) {
          this.selectProfile(defaultIndex);
        }
      }
    } catch (error) {
      console.error('加载个人信息失败:', error);
    }
  },

  showPicker() {
    if (this.data.profileList.length === 0) {
      wx.showModal({
        title: '提示',
        content: '暂无保存的个人信息，是否去添加？',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/user/profileEdit' });
          }
        }
      });
      return;
    }
    this.setData({ showProfilePicker: true });
  },

  hidePicker() {
    this.setData({ showProfilePicker: false });
  },

  onPickerChange(e) {
    const index = parseInt(e.detail.value);
    this.selectProfile(index);
    this.setData({ showProfilePicker: false });
  },

  selectProfile(index) {
    const profile = this.data.profileList[index];
    if (profile) {
      this.setData({
        selectedProfileIndex: index,
        visitorName: profile.name || '',
        visitorPhone: profile.phone || '',
        visitorIdCard: profile.idCard || ''
      });
    }
  },

  onClearProfile() {
    this.setData({
      selectedProfileIndex: -1,
      visitorName: '',
      visitorPhone: '',
      visitorIdCard: ''
    });
  },

  // 输入姓名
  onNameInput(e) {
    this.setData({ visitorName: e.detail.value });
  },

  // 输入手机号
  onPhoneInput(e) {
    this.setData({ visitorPhone: e.detail.value });
  },

  // 输入身份证号
  onIdCardInput(e) {
    this.setData({ visitorIdCard: e.detail.value });
  },

  // 同意协议
  onAgreeChange(e) {
    this.setData({ agreed: e.detail.value.length > 0 });
  },

  // 提交订单
  async onSubmit() {
    const { visitorName, visitorPhone, visitorIdCard, agreed } = this.data;

    // 表单验证
    if (!visitorName.trim()) {
      wx.showToast({ title: '请输入姓名', icon: 'none' });
      return;
    }

    if (!visitorPhone.trim()) {
      wx.showToast({ title: '请输入手机号', icon: 'none' });
      return;
    }

    if (!/^1[3-9]\d{9}$/.test(visitorPhone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' });
      return;
    }

    if (!agreed) {
      wx.showToast({ title: '请同意预约须知', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '提交中...' });

    try {
      const res = await app.request({
        url: '/ticket/order/create',
        method: 'POST',
        data: {
          userId: this.data.userInfo.id,
          visitDate: this.data.visitDate,
          sessionId: this.data.sessionId,
          ticketTypeId: this.data.ticketTypeId,
          quantity: this.data.quantity,
          visitorName: visitorName.trim(),
          visitorPhone: visitorPhone.trim(),
          visitorIdCard: visitorIdCard.trim()
        }
      });

      wx.hideLoading();

      if (res.code === 200) {
        // 跳转到支付页面
        wx.redirectTo({
          url: `/pages/ticket/myTicket?orderId=${res.data.id}&showPay=1`
        });
      } else {
        wx.showToast({ title: res.message || '提交失败', icon: 'none' });
      }
    } catch (error) {
      wx.hideLoading();
      console.error('提交订单失败:', error);
      wx.showToast({ title: '提交失败', icon: 'none' });
    }
  },

  goToProfile() {
    wx.navigateTo({ url: '/pages/user/profileEdit' });
  }
});
