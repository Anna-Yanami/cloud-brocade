# 云锦文化后台管理系统 - Docker镜像
FROM nginx:alpine

# 维护者信息
LABEL maintainer="云锦文化项目组"
LABEL description="云锦文化后台管理系统"

# 复制Nginx配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 复制静态文件到Nginx目录
COPY . /usr/share/nginx/html

# 创建必要的目录
RUN mkdir -p /var/log/nginx /etc/nginx/ssl

# 移除不需要的文件
RUN rm -f /usr/share/nginx/html/Dockerfile \
          /usr/share/nginx/html/docker-compose.yml \
          /usr/share/nginx/html/nginx.conf

# 设置权限
RUN chown -R nginx:nginx /usr/share/nginx/html && \
    chmod -R 755 /usr/share/nginx/html

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost/health || exit 1

# 暴露端口
EXPOSE 80

# 启动Nginx
CMD ["nginx", "-g", "daemon off;"]