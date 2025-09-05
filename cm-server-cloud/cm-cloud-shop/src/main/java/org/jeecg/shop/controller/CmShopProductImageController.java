package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopProductImage;
import org.jeecg.shop.service.ICmShopProductImageService;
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
 * @Description: 商品图片记录表
 * @Author: jeecg-boot
 * @Date:   2024-09-02
 * @Version: V1.0
 */
@Api(tags="商品图片记录表")
@RestController
@RequestMapping("/shop/cmShopProductImage")
@Slf4j
public class CmShopProductImageController extends JeecgController<CmShopProductImage, ICmShopProductImageService> {
	@Autowired
	private ICmShopProductImageService cmShopProductImageService;

	@GetMapping(value = "/list")
	public Result<IPage<CmShopProductImage>> queryPageList(CmShopProductImage cmShopProductImage,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopProductImage> queryWrapper = QueryGenerator.initQueryWrapper(cmShopProductImage, req.getParameterMap());
		Page<CmShopProductImage> page = new Page<CmShopProductImage>(pageNo, pageSize);
		IPage<CmShopProductImage> pageList = cmShopProductImageService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopProductImage cmShopProductImage) {
		cmShopProductImage.setDelFlag(CommonConstant.DEL_FLAG_0);
		cmShopProductImageService.save(cmShopProductImage);
		return Result.OK("添加成功！");
	}

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopProductImage cmShopProductImage) {
		cmShopProductImageService.updateById(cmShopProductImage);
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopProductImageService.removeById(id);
		return Result.OK("删除成功!");
	}

	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopProductImageService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopProductImage> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopProductImage cmShopProductImage = cmShopProductImageService.getById(id);
		if(cmShopProductImage==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopProductImage);
	}

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopProductImage cmShopProductImage) {
        return super.exportXls(request, cmShopProductImage, CmShopProductImage.class, "商品图片记录表");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopProductImage.class);
    }

}
