package com.yikai.cloudbrocade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("ticket_stock")
public class TicketStock {
    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDate visitDate;

    private Long sessionId;

    private Integer totalQuota;

    private Integer usedQuota;

    private Integer remainQuota;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 场次名称（非数据库字段）
     */
    @TableField(exist = false)
    private String sessionName;
}
