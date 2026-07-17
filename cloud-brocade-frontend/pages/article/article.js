const api = require('../../utils/api.js');

Page({
  data: {
    articles: [],
    categories: ['全部', '历史文化', '工艺介绍', '文化解读', '最新资讯'],
    currentCategory: ''
  },

  onLoad() {
    this.loadArticleList();
  },

  onShow() {
    this.loadArticleList();
  },

  loadArticleList() {
    const category = this.data.currentCategory === '全部' ? '' : this.data.currentCategory;
    api.article.getList(category).then(res => {
      this.setData({ articles: res.data || [] });
    }).catch(err => {
      console.error('加载文章失败:', err);
      this.setData({ articles: [] });
    });
  },

  onCategoryTap(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ currentCategory: category === '全部' ? '' : category });
    this.loadArticleList();
  },

  onArticleTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/article/detail?id=' + id
    });
  }
});