package com.yikai.cloudbrocade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ticket_order")
public class TicketOrder {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private LocalDate visitDate;

    private Long sessionId;

    private Long ticketTypeId;

    private Integer quantity;

    private BigDecimal totalAmount;

    private String visitorName;

    private String visitorPhone;

    private String visitorIdCard;

    /**
     * 状态: pending-待支付, paid-已支付, cancelled-已取消, refunded-已退款
     */
    private String status;

    private String qrCode;

    private LocalDateTime payTime;

    private LocalDateTime refundTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /**
     * 场次名称（非数据库字段）
     */
    @TableField(exist = false)
    private String sessionName;

    /**
     * 票种名称（非数据库字段）
     */
    @TableField(exist = false)
    private String ticketTypeName;

    /**
     * 用户昵称（非数据库字段）
     */
    @TableField(exist = false)
    private String userNickname;

    /**
     * 状态文本（非数据库字段）
     */
    @TableField(exist = false)
    private String statusText;
}
