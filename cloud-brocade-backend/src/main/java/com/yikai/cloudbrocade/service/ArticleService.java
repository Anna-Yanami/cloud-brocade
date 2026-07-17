package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.Article;
import java.util.List;

public interface ArticleService extends IService<Article> {
    List<Article> getArticleList(String category);
    Article getArticleDetail(Long id);
    boolean incrementViewCount(Long id);
}