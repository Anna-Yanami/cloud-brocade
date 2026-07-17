package com.yikai.cloudbrocade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yikai.cloudbrocade.entity.TicketStock;
import java.time.LocalDate;
import java.util.List;

public interface TicketStockService extends IService<TicketStock> {
    /**
     * 获取指定日期的库存信息
     */
    List<TicketStock> getStockByDate(LocalDate visitDate);

    /**
     * 初始化指定日期的库存
     */
    void initStock(LocalDate visitDate);

    /**
     * 初始化未来N天的库存
     */
    void initFutureStock(int days);

    /**
     * 扣减库存（所有票种共享场次库存）
     */
    boolean deductStock(LocalDate visitDate, Long sessionId, Integer quantity);

    /**
     * 恢复库存
     */
    boolean restoreStock(LocalDate visitDate, Long sessionId, Integer quantity);

    /**
     * 设置场次库存
     */
    boolean setStock(LocalDate visitDate, Long sessionId, Integer quota);
}
