package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.TicketType;
import com.yikai.cloudbrocade.mapper.TicketTypeMapper;
import com.yikai.cloudbrocade.service.TicketTypeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketTypeServiceImpl extends ServiceImpl<TicketTypeMapper, TicketType> implements TicketTypeService {

    @Override
    public List<TicketType> getActiveList() {
        LambdaQueryWrapper<TicketType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketType::getStatus, 1)
               .orderByAsc(TicketType::getSortOrder);
        return list(wrapper);
    }
}
