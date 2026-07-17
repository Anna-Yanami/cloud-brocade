package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.Article;
import com.yikai.cloudbrocade.mapper.ArticleMapper;
import com.yikai.cloudbrocade.service.ArticleService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Override
    public List<Article> getArticleList(String category) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Article::getCategory, category);
        }
        wrapper.orderByDesc(Article::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public Article getArticleDetail(Long id) {
        Article article = this.getById(id);
        if (article != null) {
            incrementViewCount(id);
        }
        return article;
    }

    @Override
    public boolean incrementViewCount(Long id) {
        Article article = this.getById(id);
        if (article != null) {
            article.setViewCount(article.getViewCount() + 1);
            return this.updateById(article);
        }
        return false;
    }
}