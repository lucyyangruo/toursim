package org.jeecg.shop.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;


import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.shop.entity.CmShopProduct;
import org.jeecg.shop.service.ICmShopProductService;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import org.apache.shiro.authz.annotation.RequiresPermissions;

/**
 * @Description: 商品记录表
 * @Author: jeecg-boot
 * @Date: 2024-08-26
 * @Version: V1.0
 */
@Api(tags = "商品记录表")
@RestController
@RequestMapping("/shop/cmShopProduct")
@Slf4j
public class CmShopProductController extends JeecgController<CmShopProduct, ICmShopProductService> {
    @Autowired
    private ICmShopProductService cmShopProductService;

    @GetMapping(value = "/querySelectList")
    public Result<List<CmShopProduct>> querySelectList() {
        return Result.OK(cmShopProductService.querySelectList());
    }

	@PermissionData(pageComponent = "business/shop/product/CmShopProductList")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopProduct>> queryPageList(CmShopProduct cmShopProduct, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
		return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
	}

    @GetMapping(value = "/cyList")
    @PermissionData(pageComponent = "business/shop/restaurant/CmShopProductList")
    public Result<IPage<CmShopProduct>> queryCYPageList(CmShopProduct cmShopProduct, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo, @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.OK(cmShopProductService.queryPageList(pageNo, pageSize, cmShopProduct));
    }

    @RequiresPermissions("shop:cm_shop_product:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody CmShopProduct cmShopProduct) {
        cmShopProductService.addCmShopProduct(cmShopProduct);
        return Result.OK("添加成功！");
    }

	@RequiresPermissions("shop:cm_shop_product:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopProduct cmShopProduct) {
		cmShopProductService.updateByIdShopProduct(cmShopProduct);
		return Result.OK("编辑成功!");
	}

	@RequiresPermissions("shop:cm_shop_product:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopProductService.removeById(id);
		return Result.OK("删除成功!");
	}

	@RequiresPermissions("shop:cm_shop_product:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopProductService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopProduct> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopProduct cmShopProduct = cmShopProductService.getById(id);
		if(cmShopProduct==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopProduct);
	}

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopProduct cmShopProduct) {
        return super.exportXls(request, cmShopProduct, CmShopProduct.class, "商品记录表");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopProduct.class);
    }

    @PermissionData(pageComponent = "business/shop/product/CmShopProductList")
    @GetMapping(value = "/getProductTypeList")
    public Result getProductStatusType(@RequestParam(name = "categoryFlag", required = false) String categoryFlag) {
        return Result.OK(cmShopProductService.getProductTypeList(categoryFlag));
    }

    @PermissionData(pageComponent = "business/shop/restaurant/CmShopProductList")
    @GetMapping(value = "/getCYProductTypeList")
    public Result getCYProductTypeList(@RequestParam(name = "categoryFlag", required = false) String categoryFlag) {
        return Result.OK(cmShopProductService.getProductTypeList(categoryFlag));
    }

}
