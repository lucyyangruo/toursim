package org.jeecg.b2b.stock.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.b2b.common.constant.B2bConstants;
import org.jeecg.b2b.stock.entity.CmB2bStockLog;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;
import org.jeecg.b2b.stock.mapper.CmB2bStockLogMapper;
import org.jeecg.b2b.stock.mapper.CmB2bSupplierStockMapper;
import org.jeecg.b2b.stock.service.ICmB2bStockService;
import org.jeecg.common.exception.JeecgBootException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class CmB2bStockServiceImpl extends ServiceImpl<CmB2bSupplierStockMapper, CmB2bSupplierStock>
        implements ICmB2bStockService {

    @Autowired
    private CmB2bStockLogMapper stockLogMapper;

    @Autowired
    private RedissonClient redissonClient;

    /** 供应商申报补货：availableQty += qty，totalQty 同步更新，记录 REPLENISH 库存流水。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replenish(String supplierId, String productId, String warehouseId, int qty, String remark) {
        String lockKey = B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(5, TimeUnit.SECONDS);
            CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
            if (stock == null) {
                stock = new CmB2bSupplierStock();
                stock.setSupplierId(supplierId);
                stock.setProductId(productId);
                stock.setWarehouseId(warehouseId);
                stock.setAvailableQty(0);
                stock.setLockedQty(0);
                stock.setTotalQty(0);
                stock.setAlertQty(0);
                stock.setCreateTime(new Date());
                save(stock);
            }
            int beforeAvailable = stock.getAvailableQty();
            stock.setAvailableQty(beforeAvailable + qty);
            stock.setTotalQty(stock.getAvailableQty() + stock.getLockedQty());
            stock.setLastReplenishTime(new Date());
            stock.setUpdateTime(new Date());
            updateById(stock);

            writeStockLog(stock, "REPLENISH", qty, beforeAvailable, stock.getAvailableQty(),
                    stock.getLockedQty(), stock.getLockedQty(), null, "REPLENISH", remark);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /** 下单时锁定供应商库存：availableQty -= qty，lockedQty += qty，记录 LOCK 库存流水（Redisson 分布式锁）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockStock(String supplierId, String productId, int qty, String bizId) {
        String lockKey = B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 5s: covers typical DB write latency under load. Longer risks holding the lock
            // through GC pauses; shorter risks false timeouts on slow connections.
            // Same timeout is used in all stock mutation methods for consistency.
            lock.lock(5, TimeUnit.SECONDS);
            CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
            if (stock == null) {
                throw new JeecgBootException("库存记录不存在，供应商：" + supplierId + " 商品：" + productId);
            }
            if (stock.getAvailableQty() < qty) {
                throw new JeecgBootException("库存不足，可售量：" + stock.getAvailableQty() + "，需要：" + qty);
            }
            int beforeAvailable = stock.getAvailableQty();
            int beforeLocked = stock.getLockedQty();
            stock.setAvailableQty(beforeAvailable - qty);
            stock.setLockedQty(beforeLocked + qty);
            stock.setUpdateTime(new Date());
            updateById(stock);

            writeStockLog(stock, "LOCK", -qty, beforeAvailable, stock.getAvailableQty(),
                    beforeLocked, stock.getLockedQty(), bizId, "STORE_ORDER", null);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /** 取消订单时解锁库存：availableQty += qty，lockedQty -= qty，记录 UNLOCK 库存流水（Redisson 分布式锁）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlockStock(String supplierId, String productId, int qty, String bizId) {
        String lockKey = B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(5, TimeUnit.SECONDS);
            CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
            if (stock == null) {
                log.warn("unlockStock: 库存记录不存在，supplierId={}, productId={}", supplierId, productId);
                return;
            }
            int beforeAvailable = stock.getAvailableQty();
            int beforeLocked = stock.getLockedQty();
            stock.setAvailableQty(beforeAvailable + qty);
            stock.setLockedQty(Math.max(0, beforeLocked - qty));
            stock.setUpdateTime(new Date());
            updateById(stock);

            writeStockLog(stock, "UNLOCK", qty, beforeAvailable, stock.getAvailableQty(),
                    beforeLocked, stock.getLockedQty(), bizId, "STORE_ORDER", "订单取消解锁");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /** 发货时正式扣减：lockedQty -= qty，totalQty 同步更新，记录 DEDUCT 库存流水（Redisson 分布式锁）。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStock(String supplierId, String productId, int qty, String bizId) {
        String lockKey = B2bConstants.STOCK_LOCK_KEY_PREFIX + supplierId + ":" + productId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.lock(5, TimeUnit.SECONDS);
            CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
            if (stock == null) {
                throw new JeecgBootException("库存记录不存在，供应商：" + supplierId + " 商品：" + productId);
            }
            int beforeAvailable = stock.getAvailableQty();
            int beforeLocked = stock.getLockedQty();
            // 正式扣减：从锁定量中扣除（发货时）
            stock.setLockedQty(Math.max(0, beforeLocked - qty));
            stock.setTotalQty(stock.getAvailableQty() + stock.getLockedQty());
            stock.setUpdateTime(new Date());
            updateById(stock);

            writeStockLog(stock, "DEDUCT", -qty, beforeAvailable, stock.getAvailableQty(),
                    beforeLocked, stock.getLockedQty(), bizId, "DELIVERY", "发货扣减");
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /** 查询指定供应商商品的当前可售库存量，库存记录不存在时返回 0。 */
    @Override
    public int getAvailableQty(String supplierId, String productId) {
        CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
        return stock != null ? stock.getAvailableQty() : 0;
    }

    /** 更新库存预警阈值，低于此值时建议触发补货提醒。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAlertQty(String supplierId, String productId, int alertQty) {
        CmB2bSupplierStock stock = baseMapper.selectBySupplierProduct(supplierId, productId);
        if (stock == null) {
            throw new JeecgBootException("库存记录不存在");
        }
        stock.setAlertQty(alertQty);
        stock.setUpdateTime(new Date());
        updateById(stock);
    }

    /** 分页查询供应商库存变动流水，可按 supplierId 和 productId 过滤，按变动时间降序。 */
    @Override
    public IPage<CmB2bStockLog> queryStockLog(String supplierId, String productId, Page<CmB2bStockLog> page) {
        QueryWrapper<CmB2bStockLog> qw = new QueryWrapper<>();
        if (supplierId != null && !supplierId.isEmpty()) {
            qw.eq("supplier_id", supplierId);
        }
        if (productId != null && !productId.isEmpty()) {
            qw.eq("product_id", productId);
        }
        qw.orderByDesc("create_time");
        return stockLogMapper.selectPage(page, qw);
    }

    private void writeStockLog(CmB2bSupplierStock stock, String changeType, int changeQty,
                                int beforeAvailable, int afterAvailable,
                                int beforeLocked, int afterLocked,
                                String bizId, String bizType, String remark) {
        CmB2bStockLog log = new CmB2bStockLog();
        log.setStockId(stock.getId());
        log.setSupplierId(stock.getSupplierId());
        log.setProductId(stock.getProductId());
        log.setChangeType(changeType);
        log.setChangeQty(changeQty);
        log.setBeforeAvailable(beforeAvailable);
        log.setAfterAvailable(afterAvailable);
        log.setBeforeLocked(beforeLocked);
        log.setAfterLocked(afterLocked);
        log.setBizId(bizId);
        log.setBizType(bizType);
        log.setRemark(remark);
        log.setCreateTime(new Date());
        stockLogMapper.insert(log);
    }
}
