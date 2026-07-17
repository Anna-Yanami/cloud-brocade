package com.yikai.cloudbrocade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yikai.cloudbrocade.entity.TicketOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketOrderMapper extends BaseMapper<TicketOrder> {

    @Select("SELECT o.*, s.name as session_name, t.name as ticket_type_name, u.nickname as user_nickname " +
            "FROM ticket_order o " +
            "LEFT JOIN ticket_session s ON o.session_id = s.id " +
            "LEFT JOIN ticket_type t ON o.ticket_type_id = t.id " +
            "LEFT JOIN sys_user u ON o.user_id = u.id " +
            "WHERE o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<TicketOrder> selectOrderListWithInfo();
}
