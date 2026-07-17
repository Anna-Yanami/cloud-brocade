package com.yikai.cloudbrocade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yikai.cloudbrocade.entity.TicketStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TicketStockMapper extends BaseMapper<TicketStock> {

    @Select("SELECT ts.*, tks.name as session_name " +
            "FROM ticket_stock ts " +
            "LEFT JOIN ticket_session tks ON ts.session_id = tks.id " +
            "WHERE ts.visit_date = #{visitDate} " +
            "ORDER BY tks.sort_order")
    List<TicketStock> selectByVisitDate(LocalDate visitDate);
}
