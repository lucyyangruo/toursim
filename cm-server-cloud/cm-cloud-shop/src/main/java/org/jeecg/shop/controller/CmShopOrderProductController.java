package org.jeecg.shop.controller;

import org.jeecg.common.api.vo.Result;
import org.jeecg.shop.entity.CmShopOrderProduct;
import org.jeecg.shop.service.ICmShopOrderProductService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;

 /**
 * @Description: cm_shop_order_product
 * @Author: jeecg-boot
 * @Date:   2024-09-10
 * @Version: V1.0
 */
@Api(tags="cm_shop_order_product")
@RestController
@RequestMapping("/shop/cmShopOrderProduct")
@Slf4j
public class CmShopOrderProductController extends JeecgController<CmShopOrderProduct, ICmShopOrderProductService> {
	@Autowired
	private ICmShopOrderProductService cmShopOrderProductService;

	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopOrderProduct cmShopOrderProduct) {
		Boolean orderProduct = cmShopOrderProductService.saveShopOrderProduct(cmShopOrderProduct);
		if (!orderProduct){
			return Result.error("添加失败！");
		}
		return Result.OK("添加成功！");
	}

}
