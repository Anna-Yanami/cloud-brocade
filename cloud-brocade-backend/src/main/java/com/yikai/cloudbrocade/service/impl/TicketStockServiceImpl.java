package com.yikai.cloudbrocade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yikai.cloudbrocade.entity.TicketSession;
import com.yikai.cloudbrocade.entity.TicketStock;
import com.yikai.cloudbrocade.mapper.TicketStockMapper;
import com.yikai.cloudbrocade.service.TicketSessionService;
import com.yikai.cloudbrocade.service.TicketStockService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class TicketStockServiceImpl extends ServiceImpl<TicketStockMapper, TicketStock> implements TicketStockService {

    @Autowired
    private TicketSessionService sessionService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    private static final String STOCK_KEY_PREFIX = "ticket:stock:";
    private static final String LOCK_KEY_PREFIX = "ticket:lock:";

    // Lua脚本：原子性检查并扣减库存
    private static final String DEDUCT_SCRIPT =
        "local stock = redis.call('GET', KEYS[1]) " +
        "if not stock then return -1 end " +
        "local stockNum = tonumber(stock) " +
        "if stockNum < tonumber(ARGV[1]) then return 0 end " +
        "redis.call('DECRBY', KEYS[1], ARGV[1]) " +
        "return 1";

    @Override
    public List<TicketStock> getStockByDate(LocalDate visitDate) {
        return baseMapper.selectByVisitDate(visitDate);
    }

    @Override
    @Transactional
    public void initStock(LocalDate visitDate) {
        List<TicketSession> sessions = sessionService.getActiveList();

        for (TicketSession session : sessions) {
            LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TicketStock::getVisitDate, visitDate)
                   .eq(TicketStock::getSessionId, session.getId());
            if (count(wrapper) == 0) {
                TicketStock stock = new TicketStock();
                stock.setVisitDate(visitDate);
                stock.setSessionId(session.getId());
                stock.setTotalQuota(session.getQuota());
                stock.setUsedQuota(0);
                stock.setRemainQuota(session.getQuota());
                save(stock);

                // 同步到Redis
                String redisKey = getStockKey(visitDate, session.getId());
                stringRedisTemplate.opsForValue().set(redisKey, String.valueOf(session.getQuota()));
            }
        }
    }

    @Override
    @Transactional
    public void initFutureStock(int days) {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < days; i++) {
            initStock(today.plusDays(i));
        }
    }

    @Override
    @Transactional
    public boolean deductStock(LocalDate visitDate, Long sessionId, Integer quantity) {
        String stockKey = getStockKey(visitDate, sessionId);
        String lockKey = getLockKey(visitDate, sessionId);

        // 使用Redisson分布式锁
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试获取锁，最多等待5秒，锁自动过期时间10秒
            boolean locked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!locked) {
                return false;
            }

            // 使用Lua脚本原子性扣减Redis库存
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(DEDUCT_SCRIPT, Long.class);
            Long result = stringRedisTemplate.execute(
                redisScript,
                Collections.singletonList(stockKey),
                String.valueOf(quantity)
            );

            if (result == null) {
                return false;
            }

            if (result == -1) {
                // Redis中没有库存数据，从数据库加载并初始化Redis
                return deductFromDatabase(visitDate, sessionId, quantity);
            } else if (result == 0) {
                // 库存不足
                return false;
            } else {
                // Redis扣减成功，同步到数据库
                syncStockToDatabase(visitDate, sessionId);
                return true;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional
    public boolean restoreStock(LocalDate visitDate, Long sessionId, Integer quantity) {
        String stockKey = getStockKey(visitDate, sessionId);
        String lockKey = getLockKey(visitDate, sessionId);

        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean locked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!locked) {
                return false;
            }

            // Redis中增加库存
            Long newStock = stringRedisTemplate.opsForValue().increment(stockKey, quantity);

            if (newStock == null) {
                // Redis中没有，从数据库恢复
                return restoreToDatabase(visitDate, sessionId, quantity);
            }

            // 同步到数据库
            syncStockToDatabase(visitDate, sessionId);
            return true;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    @Transactional
    public boolean setStock(LocalDate visitDate, Long sessionId, Integer quota) {
        String stockKey = getStockKey(visitDate, sessionId);
        String lockKey = getLockKey(visitDate, sessionId);

        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean locked = lock.tryLock(5, 10, TimeUnit.SECONDS);
            if (!locked) {
                return false;
            }

            LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TicketStock::getVisitDate, visitDate)
                   .eq(TicketStock::getSessionId, sessionId);
            TicketStock stock = getOne(wrapper);

            boolean success;
            if (stock == null) {
                stock = new TicketStock();
                stock.setVisitDate(visitDate);
                stock.setSessionId(sessionId);
                stock.setTotalQuota(quota);
                stock.setUsedQuota(0);
                stock.setRemainQuota(quota);
                success = save(stock);
            } else {
                int used = stock.getUsedQuota();
                stock.setTotalQuota(quota);
                stock.setRemainQuota(Math.max(0, quota - used));
                success = updateById(stock);
            }

            if (success) {
                // 更新Redis
                stringRedisTemplate.opsForValue().set(stockKey, String.valueOf(stock.getRemainQuota()));
            }

            return success;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 从数据库扣减库存（Redis无数据时的兜底方案）
     */
    private boolean deductFromDatabase(LocalDate visitDate, Long sessionId, Integer quantity) {
        LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketStock::getVisitDate, visitDate)
               .eq(TicketStock::getSessionId, sessionId);
        TicketStock stock = getOne(wrapper);

        if (stock == null || stock.getRemainQuota() < quantity) {
            return false;
        }

        stock.setUsedQuota(stock.getUsedQuota() + quantity);
        stock.setRemainQuota(stock.getRemainQuota() - quantity);
        boolean success = updateById(stock);

        if (success) {
            // 同步到Redis
            String redisKey = getStockKey(visitDate, sessionId);
            stringRedisTemplate.opsForValue().set(redisKey, String.valueOf(stock.getRemainQuota()));
        }

        return success;
    }

    /**
     * 恢复库存到数据库
     */
    private boolean restoreToDatabase(LocalDate visitDate, Long sessionId, Integer quantity) {
        LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TicketStock::getVisitDate, visitDate)
               .eq(TicketStock::getSessionId, sessionId);
        TicketStock stock = getOne(wrapper);

        if (stock == null) {
            return false;
        }

        stock.setUsedQuota(Math.max(0, stock.getUsedQuota() - quantity));
        stock.setRemainQuota(stock.getRemainQuota() + quantity);
        boolean success = updateById(stock);

        if (success) {
            String redisKey = getStockKey(visitDate, sessionId);
            stringRedisTemplate.opsForValue().set(redisKey, String.valueOf(stock.getRemainQuota()));
        }

        return success;
    }

    /**
     * 同步Redis库存到数据库
     */
    private void syncStockToDatabase(LocalDate visitDate, Long sessionId) {
        String stockKey = getStockKey(visitDate, sessionId);
        String stockStr = stringRedisTemplate.opsForValue().get(stockKey);

        if (stockStr != null) {
            Integer remainQuota = Integer.parseInt(stockStr);

            LambdaQueryWrapper<TicketStock> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TicketStock::getVisitDate, visitDate)
                   .eq(TicketStock::getSessionId, sessionId);
            TicketStock stock = getOne(wrapper);

            if (stock != null) {
                int totalQuota = stock.getTotalQuota();
                stock.setRemainQuota(remainQuota);
                stock.setUsedQuota(totalQuota - remainQuota);
                updateById(stock);
            }
        }
    }

    private String getStockKey(LocalDate visitDate, Long sessionId) {
        return STOCK_KEY_PREFIX + visitDate.toString() + ":" + sessionId;
    }

    private String getLockKey(LocalDate visitDate, Long sessionId) {
        return LOCK_KEY_PREFIX + visitDate.toString() + ":" + sessionId;
    }
}
