package com.yikai.cloudbrocade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yikai.cloudbrocade.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 查询订单列表（带用户信息）
     */
    @Select("SELECT o.*, u.nickname as user_nickname FROM `order` o " +
            "LEFT JOIN sys_user u ON o.user_id = u.id " +
            "WHERE o.deleted = 0 ORDER BY o.create_time DESC")
    List<Order> selectOrderListWithUser();
}
