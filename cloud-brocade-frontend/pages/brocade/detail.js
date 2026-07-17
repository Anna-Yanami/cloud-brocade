const api = require('../../utils/api.js');

Page({
  data: {
    brocade: null,
    id: null
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id });
      this.loadDetail();
    }
  },

  loadDetail() {
    api.brocade.getDetail(this.data.id).then(res => {
      this.setData({ brocade: res.data });
    });
  },

  onPreviewImage() {
    if (this.data.brocade && this.data.brocade.imageUrl) {
      wx.previewImage({
        current: this.data.brocade.imageUrl,
        urls: [this.data.brocade.imageUrl]
      });
    }
  },

  onAskAI() {
    if (!this.data.brocade) return;

    // 构建上下文信息
    const brocade = this.data.brocade;
    let context = `藏品名称：${brocade.name}\n`;
    context += `分类：${brocade.category || '未知'}\n`;
    if (brocade.tags) {
      context += `标签：${brocade.tags}\n`;
    }
    if (brocade.description) {
      context += `详细介绍：${brocade.description}\n`;
    }
    if (brocade.culturalMeaning) {
      context += `文化寓意：${brocade.culturalMeaning}`;
    }

    // 跳转到AI问答页面，带上上下文
    wx.navigateTo({
      url: `/pages/ai/ai?context=${encodeURIComponent(context)}&title=${encodeURIComponent(brocade.name)}`
    });
  },

  onShareAppMessage() {
    return {
      title: this.data.brocade ? this.data.brocade.name : '云锦文化',
      path: '/pages/brocade/detail?id=' + this.data.id
    };
  }
});