package com.yikai.cloudbrocade.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yikai.cloudbrocade.entity.TicketStock;
import com.yikai.cloudbrocade.mapper.TicketStockMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时初始化Redis库存数据
 */
@Component
public class TicketStockInitializer implements CommandLineRunner {

    @Autowired
    private TicketStockMapper ticketStockMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String STOCK_KEY_PREFIX = "ticket:stock:";

    @Override
    public void run(String... args) {
        System.out.println("正在初始化门票库存到Redis...");

        // 获取所有库存记录
        List<TicketStock> stocks = ticketStockMapper.selectList(new LambdaQueryWrapper<>());

        int count = 0;
        for (TicketStock stock : stocks) {
            String key = STOCK_KEY_PREFIX + stock.getVisitDate().toString() + ":" + stock.getSessionId();
            stringRedisTemplate.opsForValue().set(key, String.valueOf(stock.getRemainQuota()));
            count++;
        }

        System.out.println("门票库存初始化完成，共 " + count + " 条记录");
    }
}
