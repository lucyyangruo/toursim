package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopProductSku;
import org.jeecg.shop.service.ICmShopProductSkuService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;


 /**
 * @Description: cm_shop_product_sku
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Api(tags="cm_shop_product_sku")
@RestController
@RequestMapping("/shop/cmShopProductSku")
@Slf4j
public class CmShopProductSkuController extends JeecgController<CmShopProductSku, ICmShopProductSkuService> {
	@Autowired
	private ICmShopProductSkuService cmShopProductSkuService;
	

	@GetMapping(value = "/list")
	public Result<IPage<CmShopProductSku>> queryPageList(CmShopProductSku cmShopProductSku,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopProductSku> queryWrapper = QueryGenerator.initQueryWrapper(cmShopProductSku, req.getParameterMap());
		Page<CmShopProductSku> page = new Page<CmShopProductSku>(pageNo, pageSize);
		IPage<CmShopProductSku> pageList = cmShopProductSkuService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopProductSku cmShopProductSku) {
		cmShopProductSkuService.save(cmShopProductSku);
		return Result.OK("添加成功！");
	}

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopProductSku cmShopProductSku) {
		cmShopProductSkuService.updateById(cmShopProductSku);
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopProductSkuService.removeById(id);
		return Result.OK("删除成功!");
	}

	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopProductSkuService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopProductSku> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopProductSku cmShopProductSku = cmShopProductSkuService.getById(id);
		if(cmShopProductSku==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopProductSku);
	}

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopProductSku cmShopProductSku) {
        return super.exportXls(request, cmShopProductSku, CmShopProductSku.class, "cm_shop_product_sku");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopProductSku.class);
    }

}
