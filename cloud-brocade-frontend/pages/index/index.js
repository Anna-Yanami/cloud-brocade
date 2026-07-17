const app = require('../../utils/app.js');
const api = require('../../utils/api.js');

Page({
  data: {
    swiperImages: [],
    banners: [],
    brocades: [],
    articles: [],
    navItems: [
      { id: 'ticket', icon: '/assets/icons/ticket.png', text: '预约购票', url: '' },
      { id: 'intro', icon: '/assets/icons/intro.png', text: '云锦介绍', url: '' },
      { id: 'shop', icon: '/assets/icons/mall.png', text: '文创商城', url: '/pages/product/product' },
      { id: 'map', icon: '/assets/icons/map.png', text: '场馆地图', url: '' }
    ],
    currentCategory: ''
  },

  onLoad() {
    this.loadData();
  },

  onShow() {
    const token = wx.getStorageSync('token');
    if (token) {
      app.globalData.token = token;
    }
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  loadData() {
    // 加载轮播图（从API获取）
    api.banner.getActive().then(res => {
      const banners = res.data || [];
      const images = banners.map(b => b.imageUrl);
      this.setData({ banners, swiperImages: images });
    }).catch(err => {
      console.error('加载轮播图失败:', err);
      // 使用默认图片
      this.setData({
        swiperImages: [
          'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/brocade/d0cc16484799452a802e27411ba02ced.jpg'
        ]
      });
    });

    // 加载云锦图鉴
    api.brocade.getList().then(res => {
      const data = res.data || [];
      this.setData({ brocades: data.slice(0, 4) });
    }).catch(err => {
      console.error('加载图鉴失败:', err);
    });

    // 加载文章资讯
    api.article.getList().then(res => {
      const data = res.data || [];
      this.setData({ articles: data.slice(0, 2) });
    }).catch(err => {
      console.error('加载文章失败:', err);
    });

    return Promise.resolve();
  },

  onNavTap(e) {
    const id = e.currentTarget.dataset.id;
    const url = e.currentTarget.dataset.url;

    if (id === 'ticket') {
      wx.navigateTo({ url: '/pages/ticket/ticket' });
    } else if (id === 'intro') {
      wx.navigateTo({ url: '/pages/intro/intro' });
    } else if (url) {
      wx.switchTab({ url });
    } else {
      wx.showToast({ title: '功能开发中', icon: 'none' });
    }
  },

  onSwiperTap(e) {
    const index = e.currentTarget.dataset.index;
    wx.previewImage({
      current: this.data.swiperImages[index],
      urls: this.data.swiperImages
    });
  },

  onBrocadeTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/brocade/detail?id=' + id
    });
  },

  onArticleTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/article/detail?id=' + id
    });
  },

  goToBrocade() {
    wx.switchTab({ url: '/pages/brocade/brocade' });
  },

  goToArticle() {
    wx.navigateTo({ url: '/pages/article/article' });
  },

  goToProduct() {
    wx.switchTab({ url: '/pages/product/product' });
  },

  onAskAI() {
    wx.navigateTo({ url: '/pages/ai/ai' });
  }
});