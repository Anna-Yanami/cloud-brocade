# 云锦文化后台管理系统

基于纯HTML+Bootstrap+JavaScript的后台管理系统，无需构建工具，直接部署即可使用。

## 功能模块

### 已完成
1. **登录页面** - 管理员登录
2. **仪表盘** - 数据统计概览
3. **云锦图鉴管理** - 增删改查云锦图鉴
4. **商品管理** - 增删改查商城商品
5. **文章管理** - 发布、编辑文章资讯
6. **轮播图管理** - 小程序首页轮播图管理
7. **用户管理** - 查看注册用户

## 技术栈

- **前端框架**: Bootstrap 5.3
- **图标库**: Bootstrap Icons
- **HTTP请求**: Fetch API
- **存储**: LocalStorage (Token存储)

## 快速开始

### 1. 直接打开使用（开发模式）
```bash
cd cloud-brocade-admin
# 用浏览器直接打开 login.html
```

### 2. 使用本地服务器（推荐）
```bash
# Python 3
python -m http.server 8081

# Node.js
npx serve .

# 访问 http://localhost:8081
```

## 配置说明

### API地址配置
编辑 `js/config.js`:
```javascript
const CONFIG = {
    API_BASE_URL: 'http://localhost:8080/api',  // 修改为你的后端地址
    // ...
};
```

### 默认登录账号
- 用户名: `admin`
- 密码: `123456`

## 部署方式

### 方式一: Nginx部署

#### 一键启动（Windows）
```bash
start.bat
```

#### 手动配置
1. 安装Nginx: https://nginx.org/en/download.html
2. 复制配置:
```bash
copy nginx.conf C:\nginx\conf\conf.d\yunjin-admin.conf
xcopy /E /I . C:\nginx\html\admin
```
3. 启动:
```bash
nginx
```
4. 访问: http://localhost:8081

### 方式二: Docker部署

#### 一键启动（Windows）
```bash
docker.bat
```

#### 手动启动
```bash
# 仅前端
docker-compose -f docker-compose.simple.yml up -d

# 完整部署（含后端+MySQL）
docker-compose up -d
```

## 功能详情

### 云锦图鉴管理
- 添加/编辑/删除图鉴
- 分类管理（龙袍、妆花、匹料、库缎）
- 图片上传（自动上传到阿里云OSS）
- 标签管理
- 状态控制（启用/禁用）

### 商品管理
- 添加/编辑/删除商品
- 价格、库存管理
- 商品分类
- 规格设置
- 商品图片管理

### 轮播图管理
- 图片上传
- 链接设置
- 显示/隐藏控制
- 数据存储在localStorage

### 文章管理
- 发布文章
- 分类管理
- 封面图上传
- 发布状态控制

## 文件结构

```
cloud-brocade-admin/
├── login.html              # 登录页面
├── index.html              # 仪表盘主页
├── nginx.conf              # Nginx配置文件
├── Dockerfile              # Docker镜像配置
├── docker-compose.yml      # 完整Docker部署
├── docker-compose.simple.yml # 仅前端部署
├── start.bat               # Nginx一键启动脚本
├── docker.bat              # Docker一键启动脚本
├── css/
│   └── admin.css           # 样式文件
├── js/
│   ├── config.js           # 配置文件
│   ├── api.js              # API封装
│   ├── brocade.js          # 图鉴管理逻辑
│   └── product.js          # 商品管理逻辑
├── pages/
│   ├── brocade.html        # 云锦图鉴管理
│   ├── product.html        # 商品管理
│   ├── article.html        # 文章管理
│   ├── banner.html         # 轮播图管理
│   └── user.html           # 用户管理
└── README.md
```

## 注意事项

1. **跨域问题**: 开发时后端需要配置CORS
2. **环境变量**: OSS上传需要设置AccessKey环境变量
3. **HTTPS**: 生产环境建议使用HTTPS
4. **API地址**: 部署前修改 js/config.js 中的API地址

## 后续优化

1. 集成富文本编辑器（Quill、TinyMCE）
2. 轮播图数据持久化到数据库
3. 用户权限管理（RBAC）
4. 数据统计图表（ECharts）

## 技术支持

如有问题请联系指导教师或参考部署指南。