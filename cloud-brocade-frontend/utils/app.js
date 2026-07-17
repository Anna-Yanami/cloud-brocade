// 配置服务器地址
// 本地开发用: 'http://localhost:8080/api'
// 线上服务器用: 'http://你的服务器IP:8080/api'
const baseUrl = 'http://localhost:8080/api';

const app = {
  globalData: {
    userInfo: null,
    token: wx.getStorageSync('token') || null,
    baseUrl: baseUrl
  },

  // 发起请求
  request(options) {
    return new Promise((resolve, reject) => {
      console.log('Request:', this.globalData.baseUrl + options.url);
      wx.request({
        url: this.globalData.baseUrl + options.url,
        method: options.method || 'GET',
        data: options.data || {},
        timeout: 30000,
        header: {
          'Content-Type': 'application/json',
          'Authorization': this.globalData.token || ''
        },
        success: (res) => {
          console.log('Response:', res.data);
          if (res.data.code === 200) {
            resolve(res.data);
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            });
            reject(res.data);
          }
        },
        fail: (err) => {
          console.error('Request failed:', err);
          wx.showToast({
            title: '网络错误: ' + (err.errMsg || '未知错误'),
            icon: 'none',
            duration: 2000
          });
          reject(err);
        },
        complete: () => {
          wx.hideLoading();
        }
      });
    });
  },

  // 上传文件
  uploadFile(filePath) {
    return new Promise((resolve, reject) => {
      wx.uploadFile({
        url: this.globalData.baseUrl + '/file/upload',
        filePath: filePath,
        name: 'file',
        timeout: 60000,
        header: {
          'Authorization': this.globalData.token || ''
        },
        success: (res) => {
          const data = JSON.parse(res.data);
          if (data.code === 200) {
            resolve(data);
          } else {
            wx.showToast({
              title: data.message || '上传失败',
              icon: 'none'
            });
            reject(data);
          }
        },
        fail: (err) => {
          wx.showToast({
            title: '上传失败',
            icon: 'none'
          });
          reject(err);
        }
      });
    });
  }
};

module.exports = app;