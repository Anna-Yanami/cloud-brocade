const app = require('../../utils/app.js');

Page({
  data: {
    messages: [],
    inputText: '',
    context: '',
    contextTitle: '',
    loading: false,
    scrollTop: 0
  },

  onLoad(options) {
    // 如果有上下文（从图鉴详情跳转）
    if (options.context) {
      const context = decodeURIComponent(options.context);
      const contextTitle = options.title ? decodeURIComponent(options.title) : '';
      this.setData({
        context,
        contextTitle,
        messages: [{
          role: 'assistant',
          content: `您好！我是云锦文化助手。我看到您正在了解"${contextTitle || '云锦藏品'}"，有什么想问我的吗？`
        }]
      });
    } else {
      // 欢迎消息
      this.setData({
        messages: [{
          role: 'assistant',
          content: '您好！我是云锦文化助手，精通南京云锦的历史、工艺、文化内涵等知识。有什么想问我的吗？'
        }]
      });
    }
  },

  onInputChange(e) {
    this.setData({ inputText: e.detail.value });
  },

  onSend() {
    const text = this.data.inputText.trim();
    if (!text || this.data.loading) return;

    // 添加用户消息
    const messages = [...this.data.messages, { role: 'user', content: text }];
    this.setData({
      messages,
      inputText: '',
      loading: true
    });

    // 滚动到底部
    this.scrollToBottom();

    // 调用AI接口
    this.callAI(text);
  },

  callAI(message) {
    const requestData = {
      message: message
    };

    // 如果有上下文，一起发送
    if (this.data.context) {
      requestData.context = this.data.context;
    }

    app.request({
      url: '/ai/chat',
      method: 'POST',
      data: requestData
    }).then(res => {
      if (res.code === 200 && res.data) {
        const messages = [...this.data.messages, { role: 'assistant', content: res.data }];
        this.setData({ messages, loading: false });
        this.scrollToBottom();
      } else {
        const messages = [...this.data.messages, {
          role: 'assistant',
          content: '抱歉，我暂时无法回答您的问题，请稍后再试。'
        }];
        this.setData({ messages, loading: false });
        this.scrollToBottom();
      }
    }).catch(err => {
      console.error('AI调用失败:', err);
      const messages = [...this.data.messages, {
        role: 'assistant',
        content: '抱歉，服务暂时不可用，请稍后再试。'
      }];
      this.setData({ messages, loading: false });
      this.scrollToBottom();
    });
  },

  scrollToBottom() {
    wx.createSelectorQuery().in(this).select('.message-list').boundingClientRect(rect => {
      if (rect) {
        this.setData({ scrollTop: rect.height + 1000 });
      }
    }).exec();
  },

  onConfirm(e) {
    this.onSend();
  },

  // 快捷问题
  onQuickQuestion(e) {
    const question = e.currentTarget.dataset.question;
    this.setData({ inputText: question }, () => {
      this.onSend();
    });
  },

  // 清空对话
  onClearChat() {
    wx.showModal({
      title: '提示',
      content: '确定要清空对话记录吗？',
      success: (res) => {
        if (res.confirm) {
          this.setData({
            messages: [{
              role: 'assistant',
              content: this.data.context
                ? `您好！我看到您正在了解"${this.data.contextTitle}"，有什么想问我的吗？`
                : '您好！我是云锦文化助手，有什么想问我的吗？'
            }]
          });
        }
      }
    });
  }
});
