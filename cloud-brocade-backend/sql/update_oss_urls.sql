-- 更新数据库图片URL为OSS地址
-- 请先上传图片到OSS后再执行此脚本

USE cloud_brocade;

-- 更新云锦图鉴图片URL
UPDATE brocade SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/brocade/dragon_robe.png' WHERE name LIKE '%龙袍%';
UPDATE brocade SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/brocade/zhuanghua.png' WHERE name LIKE '%妆花%';
UPDATE brocade SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/brocade/kudian.png' WHERE name LIKE '%库缎%';

-- 更新商品图片URL
UPDATE product SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/product/scarf.png' WHERE name LIKE '%丝巾%';
UPDATE product SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/product/wallet.png' WHERE name LIKE '%钱包%';
UPDATE product SET image_url = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/product/tie.png' WHERE name LIKE '%领带%';

-- 更新文章封面图片URL
UPDATE article SET cover_image = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/article/history.png' WHERE title LIKE '%历史%';
UPDATE article SET cover_image = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/article/craft.png' WHERE title LIKE '%工艺%';
UPDATE article SET cover_image = 'https://yunjinwenhua-wechat.oss-cn-hangzhou.aliyuncs.com/images/article/pattern.png' WHERE title LIKE '%纹样%';

-- 验证更新结果
SELECT '云锦图鉴' as category, name, image_url FROM brocade;
SELECT '商品' as category, name, image_url FROM product;
SELECT '文章' as category, title, cover_image as image_url FROM article;