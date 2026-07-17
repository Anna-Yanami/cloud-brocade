const api = require('../../utils/api.js');

Page({
  data: {
    article: null,
    id: null
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id });
      this.loadDetail();
    }
  },

  loadDetail() {
    api.article.getDetail(this.data.id).then(res => {
      this.setData({ article: res.data });
    });
  },

  onShareAppMessage() {
    return {
      title: this.data.article ? this.data.article.title : '云锦文化',
      path: '/pages/article/detail?id=' + this.data.id
    };
  }
});