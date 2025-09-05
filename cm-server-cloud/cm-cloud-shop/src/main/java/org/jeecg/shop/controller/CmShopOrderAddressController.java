package org.jeecg.shop.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopOrderAddress;
import org.jeecg.shop.service.ICmShopOrderAddressService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;

 /**
 * @Description: 订单地址信息表
 * @Author: jeecg-boot
 * @Date:   2024-09-12
 * @Version: V1.0
 */
@Api(tags="cm_shop_order_address")
@RestController
@RequestMapping("/shop/cmShopOrderAddress")
@Slf4j
public class CmShopOrderAddressController extends JeecgController<CmShopOrderAddress, ICmShopOrderAddressService> {
	@Autowired
	private ICmShopOrderAddressService cmShopOrderAddressService;

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopOrderAddress cmShopOrderAddress) {
		cmShopOrderAddressService.updateById(cmShopOrderAddress);
		return Result.OK("编辑成功!");
	}

}
