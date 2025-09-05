package org.jeecg.shop.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.shop.entity.CmShopOrderSettled;

public interface ICmShopOrderSettledService extends IService<CmShopOrderSettled> {

    IPage<CmShopOrderSettled> queryPageList(Integer pageNo, Integer pageSize, CmShopOrderSettled cmShopOrderSettled);

}
