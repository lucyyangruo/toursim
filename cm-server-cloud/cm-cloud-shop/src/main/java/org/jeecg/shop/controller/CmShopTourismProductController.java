package org.jeecg.shop.controller;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.shop.entity.CmShopTourismProduct;
import org.jeecg.shop.service.ICmShopTourismProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;

import java.util.List;

/**
 * @Description: 旅游产品表
 * @Author: jeecg-boot
 * @Date:   2024-11-04
 * @Version: V1.0
 */
@Api(tags="旅游产品表")
@RestController
@RequestMapping("/shop/cmShopTourismProduct")
@Slf4j
public class CmShopTourismProductController extends JeecgController<CmShopTourismProduct, ICmShopTourismProductService> {
	@Autowired
	private ICmShopTourismProductService cmShopTourismProductService;

	 /**
	  * 旅游产品下拉列表
	  */
	 @GetMapping(value = "/optionList")
	 @PermissionData(pageComponent = "business/shop/tourism/scenic/optionList")
	 public Result<List<CmShopTourismProduct>> optionList(CmShopTourismProduct cmShopTourismProduct) {
		 return Result.OK(cmShopTourismProductService.optionList(cmShopTourismProduct));
	 }

	@GetMapping(value = "/list")
	@PermissionData(pageComponent = "business/shop/tourism/scenic/CmShopScenicInfoList")
	public Result<IPage<CmShopTourismProduct>> queryPageList(CmShopTourismProduct cmShopTourismProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopTourismProductService.queryPageList(cmShopTourismProduct, pageNo,pageSize));
	}

	@PostMapping(value = "/addTourismProduct")
	public Result<String> addTourismProduct(@RequestBody JSONObject jsonObject) {
		Boolean TourismProduct = cmShopTourismProductService.addTourismProduct(jsonObject);
		if (!TourismProduct) {
			return Result.error("添加失败！");
		}
		return Result.OK("添加成功！");
	}

	@PostMapping(value = "/editTourismProduct")
	public Result<String> editTourismProduct(@RequestBody JSONObject jsonObject) {
		Boolean TourismProduct = cmShopTourismProductService.editTourismProduct(jsonObject);
		if (!TourismProduct) {
			return Result.error("编辑失败！");
		}
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/deleteTourismProduct")
	public Result<String> deleteTourismProduct(@RequestParam(name="id",required=true) String id) {
		Boolean TourismProduct = cmShopTourismProductService.removeById(id);
		if (!TourismProduct){
			return Result.error("删除失败!");
		}
		return Result.OK("删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopTourismProduct> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopTourismProduct cmShopTourismProduct = cmShopTourismProductService.getById(id);
		if(cmShopTourismProduct==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopTourismProduct);
	}

	@PostMapping(value = "/auditTourismProduct")
	 public Result auditTourismProduct(@RequestBody CmShopTourismProduct cmShopTourismProduct) {
		boolean TourismProduct = cmShopTourismProductService.updateById(cmShopTourismProduct);
		if (!TourismProduct) {
			return Result.error("审核失败！");
		}
		return Result.error("审核成功！");
	}

}
