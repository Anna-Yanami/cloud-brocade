package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.TicketSession;
import java.util.List;

public interface TicketSessionService extends IService<TicketSession> {
    List<TicketSession> getActiveList();
}
