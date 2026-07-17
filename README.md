# 云锦文化小程序 (Cloud Brocade)

南京云锦文化展示小程序毕业设计项目，包含三个子模块：

| 模块 | 目录 | 说明 |
|------|------|------|
| 后端 | `cloud-brocade-backend` | Spring Boot + MyBatis-Plus + MySQL + Redis，含 AI 问答（阿里云通义千问） |
| 前端（微信小程序） | `cloud-brocade-frontend` | 云锦文化展示、图鉴、AI 问答、预约购票 |
| 管理后台 | `cloud-brocade-admin` | HTML/JS 管理后台，对文章、横幅、图鉴、商品、订单、票务等进行管理 |

## AI 问答模块说明

AI 模块位于 `cloud-brocade-backend/.../controller/AIController.java`，接入阿里云 DashScope（通义千问 `qwen-plus`）。

- API Key 通过环境变量 `DASHSCOPE_API_KEY` 注入，**未硬编码**。
- 阿里云 OSS AccessKey 同样通过环境变量 `ALIBABA_CLOUD_ACCESS_KEY_ID` / `ALIBABA_CLOUD_ACCESS_KEY_SECRET` 注入。

## 环境变量

运行后端前请配置以下环境变量：

```
DASHSCOPE_API_KEY=你的通义千问API Key
ALIBABA_CLOUD_ACCESS_KEY_ID=你的阿里云AccessKey ID
ALIBABA_CLOUD_ACCESS_KEY_SECRET=你的阿里云AccessKey Secret
```
