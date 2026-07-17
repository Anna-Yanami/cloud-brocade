// 配置文件
const CONFIG = {
    // API基础URL
    API_BASE_URL: 'http://localhost:8080/api',

    // 每页显示数量
    PAGE_SIZE: 10,

    // 图片上传配置
    UPLOAD: {
        maxSize: 10 * 1024 * 1024, // 10MB
        allowedTypes: ['image/jpeg', 'image/png', 'image/gif', 'image/webp'],
        ossBaseUrl: 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com'
    },

    // 轮播图配置
    BANNER: {
        maxCount: 5,
        recommendedSize: { width: 750, height: 400 }
    }
};

// 状态映射
const STATUS_MAP = {
    0: { text: '禁用', class: 'badge bg-secondary' },
    1: { text: '启用', class: 'badge bg-success' }
};

// 分类选项
const CATEGORIES = {
    brocade: ['织锦类', '世界织锦', '早期图稿', '意匠稿', '其他'],
    product: ['配饰', '服饰', '工艺品', '其他'],
    article: ['历史文化', '工艺介绍', '文化解读', '最新资讯']
};

// 导出配置
if (typeof module !== 'undefined' && module.exports) {
    module.exports = CONFIG;
}