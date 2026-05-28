package org.jeecg.b2b.stock.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.b2b.stock.entity.CmB2bStockLog;
import org.jeecg.b2b.stock.entity.CmB2bSupplierStock;

public interface ICmB2bStockService extends IService<CmB2bSupplierStock> {

    /**
     * 供应商补货（available_qty += qty）
     */
    void replenish(String supplierId, String productId, String warehouseId, int qty, String remark);

    /**
     * 下单时锁定库存（Redisson 分布式锁）
     */
    void lockStock(String supplierId, String productId, int qty, String bizId);

    /**
     * 取消订单时归还锁定库存
     */
    void unlockStock(String supplierId, String productId, int qty, String bizId);

    /**
     * 发货时正式扣减（available_qty -= qty, locked_qty -= qty）
     */
    void deductStock(String supplierId, String productId, int qty, String bizId);

    /**
     * 查询可用库存
     */
    int getAvailableQty(String supplierId, String productId);

    /**
     * 更新预警阈值
     */
    void updateAlertQty(String supplierId, String productId, int alertQty);

    /**
     * 查询库存日志（分页）
     */
    IPage<CmB2bStockLog> queryStockLog(String supplierId, String productId, Page<CmB2bStockLog> page);
}
