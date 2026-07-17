package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.Product;
import java.util.List;

public interface ProductService extends IService<Product> {
    List<Product> getProductList(String category);
    Product getProductDetail(Long id);
    boolean updateStock(Long id, Integer quantity);
}