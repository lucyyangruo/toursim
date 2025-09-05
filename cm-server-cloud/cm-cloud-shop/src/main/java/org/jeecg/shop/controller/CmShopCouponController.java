package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopCoupon;
import org.jeecg.shop.service.ICmShopCouponService;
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
 * @Description: 优惠券记录表
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
@Api(tags="优惠券记录表")
@RestController
@RequestMapping("/shop/cmShopCoupon")
@Slf4j
public class CmShopCouponController extends JeecgController<CmShopCoupon, ICmShopCouponService> {
	@Autowired
	private ICmShopCouponService cmShopCouponService;

	@PermissionData(pageComponent = "business/shop/product/CmShopCouponList")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopCoupon>> queryPageList(CmShopCoupon cmShopCoupon, @RequestParam(name="pageNo", defaultValue="1") Integer pageNo, @RequestParam(name="pageSize", defaultValue="10") Integer pageSize, HttpServletRequest req) {
		Page<CmShopCoupon> page = new Page<CmShopCoupon>(pageNo, pageSize);
		IPage<CmShopCoupon> pageList = cmShopCouponService.queryPageList(page, cmShopCoupon);
		return Result.OK(pageList);
	}

	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopCoupon cmShopCoupon) {
		cmShopCouponService.saveShopCoupon(cmShopCoupon);
		return Result.OK("添加成功！");
	}

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopCoupon cmShopCoupon) {
		cmShopCouponService.updateShopCouponById(cmShopCoupon);
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopCouponService.removeById(id);
		return Result.OK("删除成功!");
	}

	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopCouponService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopCoupon> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopCoupon cmShopCoupon = cmShopCouponService.getById(id);
		if(cmShopCoupon==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopCoupon);
	}

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopCoupon cmShopCoupon) {
        return super.exportXls(request, cmShopCoupon, CmShopCoupon.class, "优惠券记录表");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopCoupon.class);
    }

}
