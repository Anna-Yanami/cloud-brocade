Page({
  data: {
    cart: [],
    totalPrice: 0,
    selectedCount: 0,
    selectAll: false
  },

  onShow() {
    this.loadCart();
  },

  loadCart() {
    let cart = wx.getStorageSync('cart') || [];
    // 确保所有商品都有selected属性
    cart = cart.map(item => ({
      ...item,
      selected: item.selected !== false
    }));
    this.setData({ cart });
    this.calculateTotal();
  },

  calculateTotal() {
    let total = 0;
    let count = 0;
    let allSelected = true;

    this.data.cart.forEach(item => {
      if (item.selected) {
        total += item.price * item.quantity;
        count += item.quantity;
      } else {
        allSelected = false;
      }
    });

    // 如果购物车为空，全选也应该是false
    if (this.data.cart.length === 0) {
      allSelected = false;
    }

    this.setData({
      totalPrice: total.toFixed(2),
      selectedCount: count,
      selectAll: allSelected
    });
  },

  // 单选
  onSelectItem(e) {
    const index = e.currentTarget.dataset.index;
    let cart = this.data.cart;
    cart[index].selected = !cart[index].selected;
    this.setData({ cart });
    wx.setStorageSync('cart', cart);
    this.calculateTotal();
  },

  // 全选
  onSelectAll() {
    let cart = this.data.cart;
    const newSelectAll = !this.data.selectAll;
    cart = cart.map(item => ({
      ...item,
      selected: newSelectAll
    }));
    this.setData({ cart, selectAll: newSelectAll });
    wx.setStorageSync('cart', cart);
    this.calculateTotal();
  },

  onMinus(e) {
    const index = e.currentTarget.dataset.index;
    let cart = this.data.cart;
    if (cart[index].quantity > 1) {
      cart[index].quantity -= 1;
      this.setData({ cart });
      wx.setStorageSync('cart', cart);
      this.calculateTotal();
    }
  },

  onPlus(e) {
    const index = e.currentTarget.dataset.index;
    let cart = this.data.cart;
    if (cart[index].quantity < (cart[index].stock || 99)) {
      cart[index].quantity += 1;
      this.setData({ cart });
      wx.setStorageSync('cart', cart);
      this.calculateTotal();
    }
  },

  onDelete(e) {
    const index = e.currentTarget.dataset.index;
    let cart = this.data.cart;
    cart.splice(index, 1);
    this.setData({ cart });
    wx.setStorageSync('cart', cart);
    this.calculateTotal();
    wx.showToast({ title: '已删除', icon: 'success' });
  },

  onCheckout() {
    // 获取选中的商品
    const selectedItems = this.data.cart.filter(item => item.selected);
    if (selectedItems.length === 0) {
      wx.showToast({ title: '请选择商品', icon: 'none' });
      return;
    }

    // 保存选中的商品到临时存储
    wx.setStorageSync('checkoutItems', selectedItems);
    wx.navigateTo({ url: '/pages/order/order' });
  },

  goToProduct() {
    wx.switchTab({ url: '/pages/product/product' });
  }
});
