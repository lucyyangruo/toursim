package org.jeecg.shop.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.shop.entity.CmShopProductComment;
import org.jeecg.shop.service.ICmShopProductCommentService;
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
 * @Description: cm_shop_product_comment
 * @Author: jeecg-boot
 * @Date:   2024-08-29
 * @Version: V1.0
 */
@Api(tags="cm_shop_product_comment")
@RestController
@RequestMapping("/shop/cmShopProductComment")
@Slf4j
public class CmShopProductCommentController extends JeecgController<CmShopProductComment, ICmShopProductCommentService> {
	@Autowired
	private ICmShopProductCommentService cmShopProductCommentService;

	@PermissionData(pageComponent = "business/shop/product/CmShopProductCommentList")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopProductComment>> queryPageList(CmShopProductComment cmShopProductComment,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopProductComment> queryWrapper = QueryGenerator.initQueryWrapper(cmShopProductComment, req.getParameterMap());
		Page<CmShopProductComment> page = new Page<CmShopProductComment>(pageNo, pageSize);
		IPage<CmShopProductComment> pageList = cmShopProductCommentService.queryPageList(page, queryWrapper);
		return Result.OK(pageList);
	}

	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopProductComment cmShopProductComment) {
		cmShopProductCommentService.updateById(cmShopProductComment);
		return Result.OK("编辑成功!");
	}

	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopProductCommentService.removeById(id);
		return Result.OK("删除成功!");
	}

	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopProductCommentService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	@GetMapping(value = "/queryById")
	public Result<CmShopProductComment> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopProductComment cmShopProductComment = cmShopProductCommentService.getById(id);
		if(cmShopProductComment==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopProductComment);
	}

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopProductComment cmShopProductComment) {
        return super.exportXls(request, cmShopProductComment, CmShopProductComment.class, "cm_shop_product_comment");
    }

    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopProductComment.class);
    }

}
