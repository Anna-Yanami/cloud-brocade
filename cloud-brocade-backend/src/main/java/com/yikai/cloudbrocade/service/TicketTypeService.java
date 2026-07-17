package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.TicketType;
import java.util.List;

public interface TicketTypeService extends IService<TicketType> {
    List<TicketType> getActiveList();
}
