const api = require('../../utils/api.js');

Page({
  data: {
    products: [],
    categories: ['全部', '配饰', '服饰', '工艺品', '家居', '其他'],
    currentCategory: '',
    cartCount: 0,
    cartTotal: 0
  },

  onLoad() {
    this.loadProductList();
  },

  onShow() {
    this.updateCartInfo();
  },

  loadProductList() {
    const category = this.data.currentCategory === '全部' ? '' : this.data.currentCategory;
    api.product.getList(category).then(res => {
      this.setData({ products: res.data });
    });
  },

  updateCartInfo() {
    const cart = wx.getStorageSync('cart') || [];
    let count = 0;
    let total = 0;
    cart.forEach(item => {
      if (item.selected !== false) {
        count += item.quantity;
        total += item.price * item.quantity;
      }
    });
    this.setData({
      cartCount: count,
      cartTotal: total.toFixed(2)
    });
  },

  onCategoryTap(e) {
    const category = e.currentTarget.dataset.category;
    this.setData({ currentCategory: category === '全部' ? '' : category });
    this.loadProductList();
  },

  onProductTap(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: '/pages/product/detail?id=' + id
    });
  },

  onAddToCart(e) {
    const product = e.currentTarget.dataset.product;
    let cart = wx.getStorageSync('cart') || [];
    const index = cart.findIndex(item => item.id === product.id);
    if (index > -1) {
      cart[index].quantity += 1;
    } else {
      cart.push({ ...product, quantity: 1, selected: true });
    }
    wx.setStorageSync('cart', cart);
    wx.showToast({ title: '已加入购物车', icon: 'success' });
    this.updateCartInfo();
  },

  goToCart() {
    wx.navigateTo({
      url: '/pages/cart/cart'
    });
  }
});
