package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.TicketSession;
import com.yikai.cloudbrocade.mapper.TicketSessionMapper;
import com.yikai.cloudbrocade.service.TicketSessionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TicketSessionServiceImpl extends ServiceImpl<TicketSessionMapper, TicketSession> implements TicketSessionService {

    @Override
    public List<TicketSession> getActiveList() {
        LambdaQueryWrapper<TicketSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketSession::getStatus, 1)
               .orderByAsc(TicketSession::getSortOrder);
        return list(wrapper);
    }
}
