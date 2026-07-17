const app = require('../../utils/app.js');

Page({
  data: {
    // 票种和场次
    ticketTypes: [],
    sessions: [],

    // 日期相关
    currentYear: 0,
    currentMonth: 0,
    monthTitle: '',
    days: [],
    selectedDate: null,
    selectedDateStr: '',

    // 选择相关
    selectedSession: null,
    selectedTicketType: null,
    quantity: 1,

    // 库存信息（按场次）
    stockInfo: [],

    // 计算价格
    totalPrice: 0,

    // 用户信息
    isLoggedIn: false,
    userInfo: null
  },

  onLoad() {
    this.initCurrentMonth();
    this.loadTicketTypes();
    this.loadSessions();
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
    }
  },

  initCurrentMonth() {
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth();

    this.setData({
      currentYear: year,
      currentMonth: month,
      monthTitle: `${year}年${month + 1}月`,
      days: this.generateDays(year, month)
    });
  },

  generateDays(year, month) {
    const days = [];
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    const firstDay = new Date(year, month, 1);
    const lastDay = new Date(year, month + 1, 0);
    const startWeekDay = firstDay.getDay();

    // 填充上月空白
    for (let i = 0; i < startWeekDay; i++) {
      days.push({ empty: true });
    }

    // 填充当月日期
    for (let i = 1; i <= lastDay.getDate(); i++) {
      const date = new Date(year, month, i);
      date.setHours(0, 0, 0, 0);
      const isPast = date < today;
      const dateStr = this.formatDate(date);

      days.push({
        day: i,
        dateStr: dateStr,
        isPast: isPast,
        isToday: date.getTime() === today.getTime(),
        isSelected: false
      });
    }

    return days;
  },

  formatDate(date) {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}`;
  },

  prevMonth() {
    let year = this.data.currentYear;
    let month = this.data.currentMonth - 1;

    if (month < 0) {
      month = 11;
      year--;
    }

    this.setData({
      currentYear: year,
      currentMonth: month,
      monthTitle: `${year}年${month + 1}月`,
      days: this.generateDays(year, month),
      selectedDate: null,
      selectedDateStr: '',
      selectedSession: null,
      selectedTicketType: null,
      stockInfo: []
    });
  },

  nextMonth() {
    let year = this.data.currentYear;
    let month = this.data.currentMonth + 1;

    if (month > 11) {
      month = 0;
      year++;
    }

    this.setData({
      currentYear: year,
      currentMonth: month,
      monthTitle: `${year}年${month + 1}月`,
      days: this.generateDays(year, month),
      selectedDate: null,
      selectedDateStr: '',
      selectedSession: null,
      selectedTicketType: null,
      stockInfo: []
    });
  },

  onSelectDate(e) {
    const index = e.currentTarget.dataset.index;
    const day = this.data.days[index];

    if (day.empty || day.isPast) return;

    const days = this.data.days.map((d, i) => {
      return { ...d, isSelected: i === index };
    });

    this.setData({
      days: days,
      selectedDate: day.dateStr,
      selectedDateStr: day.dateStr,
      selectedSession: null,
      selectedTicketType: null,
      stockInfo: []
    });

    this.loadStock(day.dateStr);
  },

  async loadTicketTypes() {
    try {
      const res = await app.request({
        url: '/ticket/types',
        method: 'GET'
      });
      if (res.code === 200) {
        this.setData({ ticketTypes: res.data || [] });
      }
    } catch (error) {
      console.error('加载票种失败:', error);
    }
  },

  async loadSessions() {
    try {
      const res = await app.request({
        url: '/ticket/sessions',
        method: 'GET'
      });
      if (res.code === 200) {
        this.setData({ sessions: res.data || [] });
      }
    } catch (error) {
      console.error('加载场次失败:', error);
    }
  },

  async loadStock(visitDate) {
    try {
      const res = await app.request({
        url: '/ticket/stock?visitDate=' + visitDate,
        method: 'GET'
      });
      if (res.code === 200) {
        const stockInfo = res.data || [];
        this.setData({ stockInfo });

        // 将库存信息合并到场次中
        const sessions = this.data.sessions.map(session => {
          const stock = stockInfo.find(s => s.sessionId === session.id);
          return {
            ...session,
            remainQuota: stock ? stock.remainQuota : session.quota
          };
        });
        this.setData({ sessions });
      }
    } catch (error) {
      console.error('加载库存失败:', error);
    }
  },

  // 获取场次剩余库存
  getSessionRemainQuota(sessionId) {
    const session = this.data.sessions.find(s => s.id === sessionId);
    return session ? (session.remainQuota || session.quota) : 0;
  },

  onSelectSession(e) {
    const sessionId = e.currentTarget.dataset.id;
    const session = this.data.sessions.find(s => s.id === sessionId);

    // 检查库存
    const remainQuota = this.getSessionRemainQuota(sessionId);
    if (remainQuota <= 0) {
      wx.showToast({ title: '该场次已约满', icon: 'none' });
      return;
    }

    this.setData({
      selectedSession: session,
      selectedTicketType: null
    });
  },

  onSelectTicketType(e) {
    const typeId = e.currentTarget.dataset.id;
    const ticketType = this.data.ticketTypes.find(t => t.id === typeId);

    this.setData({
      selectedTicketType: ticketType
    });

    this.calculatePrice();
  },

  onQuantityChange(e) {
    const action = e.currentTarget.dataset.action;
    let quantity = this.data.quantity;

    // 获取场次剩余库存
    const remainQuota = this.getSessionRemainQuota(this.data.selectedSession.id);

    if (action === 'minus' && quantity > 1) {
      quantity--;
    } else if (action === 'plus') {
      if (quantity < remainQuota) {
        quantity++;
      } else {
        wx.showToast({ title: '库存不足', icon: 'none' });
        return;
      }
    }

    this.setData({ quantity });
    this.calculatePrice();
  },

  calculatePrice() {
    const { selectedTicketType, quantity } = this.data;
    if (selectedTicketType) {
      const total = parseFloat(selectedTicketType.price) * quantity;
      this.setData({ totalPrice: total.toFixed(2) });
    }
  },

  onSubmit() {
    if (!this.data.isLoggedIn) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    if (!this.data.selectedDate) {
      wx.showToast({ title: '请选择参观日期', icon: 'none' });
      return;
    }

    if (!this.data.selectedSession) {
      wx.showToast({ title: '请选择场次', icon: 'none' });
      return;
    }

    if (!this.data.selectedTicketType) {
      wx.showToast({ title: '请选择票种', icon: 'none' });
      return;
    }

    wx.navigateTo({
      url: `/pages/ticket/fillInfo?visitDate=${this.data.selectedDate}&sessionId=${this.data.selectedSession.id}&sessionName=${encodeURIComponent(this.data.selectedSession.name)}&ticketTypeId=${this.data.selectedTicketType.id}&ticketTypeName=${encodeURIComponent(this.data.selectedTicketType.name)}&quantity=${this.data.quantity}&totalPrice=${this.data.totalPrice}`
    });
  }
});
