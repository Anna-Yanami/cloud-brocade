package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.Brocade;
import com.yikai.cloudbrocade.mapper.BrocadeMapper;
import com.yikai.cloudbrocade.service.BrocadeService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BrocadeServiceImpl extends ServiceImpl<BrocadeMapper, Brocade> implements BrocadeService {

    @Override
    public List<Brocade> getBrocadeList(String category, String tag, String keyword) {
        LambdaQueryWrapper<Brocade> wrapper = new LambdaQueryWrapper<>();

        // 分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Brocade::getCategory, category);
        }

        // 标签筛选
        if (tag != null && !tag.isEmpty()) {
            wrapper.like(Brocade::getTags, tag);
        }

        // 关键词搜索（搜索名称、描述、标签）
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(Brocade::getName, keyword)
                .or()
                .like(Brocade::getDescription, keyword)
                .or()
                .like(Brocade::getTags, keyword)
                .or()
                .like(Brocade::getCulturalMeaning, keyword)
            );
        }

        wrapper.orderByDesc(Brocade::getCreateTime);
        List<Brocade> list = this.list(wrapper);
        System.out.println("Brocade list query result: " + list.size() + " items");
        return list;
    }

    @Override
    public Brocade getBrocadeDetail(Long id) {
        return this.getById(id);
    }
}