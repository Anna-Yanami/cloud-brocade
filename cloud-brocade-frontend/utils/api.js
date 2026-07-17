const app = require('./app.js');

// API 接口
const api = {
  // 用户相关
  user: {
    login(username, password) {
      return app.request({
        url: '/user/login',
        method: 'POST',
        data: { username, password }
      });
    },
    register(userInfo) {
      return app.request({
        url: '/user/register',
        method: 'POST',
        data: userInfo
      });
    },
    getUserInfo(id) {
      return app.request({
        url: `/user/${id}`,
        method: 'GET'
      });
    },
    updateUser(userInfo) {
      return app.request({
        url: '/user/update',
        method: 'PUT',
        data: userInfo
      });
    }
  },

  // 云锦图鉴相关
  brocade: {
    getList(category, tag, keyword) {
      const data = {};
      if (category) data.category = category;
      if (tag) data.tag = tag;
      if (keyword) data.keyword = keyword;
      return app.request({
        url: '/brocade/list',
        method: 'GET',
        data: data
      });
    },
    getDetail(id) {
      return app.request({
        url: `/brocade/${id}`,
        method: 'GET'
      });
    },
    add(brocade) {
      return app.request({
        url: '/brocade/add',
        method: 'POST',
        data: brocade
      });
    },
    update(brocade) {
      return app.request({
        url: '/brocade/update',
        method: 'PUT',
        data: brocade
      });
    },
    delete(id) {
      return app.request({
        url: `/brocade/${id}`,
        method: 'DELETE'
      });
    }
  },

  // 商品相关
  product: {
    getList(category) {
      const data = {};
      if (category) data.category = category;
      return app.request({
        url: '/product/list',
        method: 'GET',
        data: data
      });
    },
    getDetail(id) {
      return app.request({
        url: `/product/${id}`,
        method: 'GET'
      });
    },
    add(product) {
      return app.request({
        url: '/product/add',
        method: 'POST',
        data: product
      });
    },
    update(product) {
      return app.request({
        url: '/product/update',
        method: 'PUT',
        data: product
      });
    },
    delete(id) {
      return app.request({
        url: `/product/${id}`,
        method: 'DELETE'
      });
    }
  },

  // 文章相关
  article: {
    getList(category) {
      const data = {};
      if (category) data.category = category;
      return app.request({
        url: '/article/list',
        method: 'GET',
        data: data
      });
    },
    getDetail(id) {
      return app.request({
        url: `/article/${id}`,
        method: 'GET'
      });
    },
    add(article) {
      return app.request({
        url: '/article/add',
        method: 'POST',
        data: article
      });
    },
    update(article) {
      return app.request({
        url: '/article/update',
        method: 'PUT',
        data: article
      });
    },
    delete(id) {
      return app.request({
        url: `/article/${id}`,
        method: 'DELETE'
      });
    }
  },

  // 轮播图相关
  banner: {
    getActive() {
      return app.request({
        url: '/banner/active',
        method: 'GET'
      });
    },
    getList() {
      return app.request({
        url: '/banner/list',
        method: 'GET'
      });
    },
    add(banner) {
      return app.request({
        url: '/banner/add',
        method: 'POST',
        data: banner
      });
    },
    update(banner) {
      return app.request({
        url: '/banner/update',
        method: 'PUT',
        data: banner
      });
    },
    delete(id) {
      return app.request({
        url: `/banner/${id}`,
        method: 'DELETE'
      });
    }
  }
};

module.exports = api;