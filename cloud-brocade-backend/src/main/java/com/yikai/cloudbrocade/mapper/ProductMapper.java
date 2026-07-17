package com.yikai.cloudbrocade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yikai.cloudbrocade.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}