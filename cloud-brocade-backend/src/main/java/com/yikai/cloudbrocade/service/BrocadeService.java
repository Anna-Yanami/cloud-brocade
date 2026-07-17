package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.Brocade;
import java.util.List;

public interface BrocadeService extends IService<Brocade> {
    List<Brocade> getBrocadeList(String category, String tag, String keyword);
    Brocade getBrocadeDetail(Long id);
}