const api = require('../../utils/api.js');

Page({
  data: {
    product: null,
    quantity: 1,
    id: null,
    cartCount: 0
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ id: options.id });
      this.loadDetail();
    }
  },

  onShow() {
    this.updateCartCount();
  },

  loadDetail() {
    api.product.getDetail(this.data.id).then(res => {
      this.setData({ product: res.data });
    });
  },

  updateCartCount() {
    const cart = wx.getStorageSync('cart') || [];
    let count = 0;
    cart.forEach(item => {
      count += item.quantity;
    });
    this.setData({ cartCount: count });
  },

  onMinus() {
    if (this.data.quantity > 1) {
      this.setData({ quantity: this.data.quantity - 1 });
    }
  },

  onPlus() {
    if (this.data.product && this.data.quantity < this.data.product.stock) {
      this.setData({ quantity: this.data.quantity + 1 });
    }
  },

  onAddToCart() {
    if (!this.data.product) return;

    let cart = wx.getStorageSync('cart') || [];
    const index = cart.findIndex(item => item.id === this.data.product.id);
    if (index > -1) {
      cart[index].quantity += this.data.quantity;
    } else {
      cart.push({ ...this.data.product, quantity: this.data.quantity, selected: true });
    }
    wx.setStorageSync('cart', cart);
    wx.showToast({ title: '已加入购物车', icon: 'success' });
    this.updateCartCount();
  },

  onBuyNow() {
    // 直接购买
    if (!this.data.product) return;

    const orderItem = {
      ...this.data.product,
      quantity: this.data.quantity,
      selected: true
    };
    wx.setStorageSync('checkoutItems', [orderItem]);
    wx.navigateTo({ url: '/pages/order/order' });
  },

  goToCart() {
    wx.navigateTo({ url: '/pages/cart/cart' });
  }
});
