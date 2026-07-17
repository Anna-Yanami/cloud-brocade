package com.yikai.cloudbrocade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private BigDecimal totalAmount;

    /**
     * 订单状态: pending-待支付, paid-已支付, shipped-已发货, completed-已完成, cancelled-已取消
     */
    private String status;

    private String receiverName;

    private String receiverPhone;

    private String receiverAddress;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 订单详情列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<OrderItem> orderItems;

    /**
     * 用户昵称（非数据库字段，用于显示）
     */
    @TableField(exist = false)
    private String userNickname;
}
