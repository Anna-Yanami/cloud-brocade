const api = require('../../utils/api.js');

Page({
  data: {
    brocades: [],
    categories: ['全部', '织锦类', '世界织锦', '早期图稿', '意匠稿'],
    currentCategory: '',
    searchKeyword: '',
    isSearching: false
  },

  onLoad() {
    this.loadBrocadeList();
  },

  onShow() {
    this.loadBrocadeList();
  },

  loadBrocadeList() {
    const category = this.data.currentCategory === '全部' ? '' : this.data.currentCategory;
    const keyword = this.data.searchKeyword.trim();

    api.brocade.getList(category, '', keyword)
      .then(res => {
        this.setData({
          brocades: res.data || [],
          isSearching: keyword.length > 0
        });
      }).catch(err => {
        console.error('加载图鉴失败:', err);
        this.setData({ brocades: [] });
      });
  },

  onSearchInput(e) {
    this.setData({ searchKeyword: e.detail.value });
  },

  onSearch() {
    this.loadBrocadeList();
  },

  onClearSearch() {
    this.setData({ searchKeyword: '', isSearching: false });
    this.loadBrocadeList();
  },

  onCategoryTap(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ currentCategory: category === '全部' ? '' : category });
    this.loadBrocadeList();
  },

  onBrocadeTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/brocade/detail?id=' + id
    });
  },

  onPullDownRefresh() {
    this.loadBrocadeList();
    wx.stopPullDownRefresh();
  }
});