package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.CmLiveServeItem;
import org.jeecg.shop.service.ICmLiveServeItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: cm_live_serve_item
 * @Author: jeecg-boot
 * @Date:   2024-09-05
 * @Version: V1.0
 */
@Api(tags="cm_live_serve_item")
@RestController
@RequestMapping("/shop/cmLiveServeItem")
@Slf4j
public class CmLiveServeItemController extends JeecgController<CmLiveServeItem, ICmLiveServeItemService> {
	@Autowired
	private ICmLiveServeItemService cmLiveServeItemService;

	/**
	 * 分页列表查询
	 *
	 * @param cmLiveServeItem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_live_serve_item-分页列表查询")
	@PermissionData(pageComponent = "business/shfw/serviceList/CmLiveServeItemList")
	@ApiOperation(value="cm_live_serve_item-分页列表查询", notes="cm_live_serve_item-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveServeItem>> queryPageList(CmLiveServeItem cmLiveServeItem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmLiveServeItem> queryWrapper = QueryGenerator.initQueryWrapper(cmLiveServeItem, req.getParameterMap());
		Page<CmLiveServeItem> page = new Page<CmLiveServeItem>(pageNo, pageSize);
		IPage<CmLiveServeItem> pageList = cmLiveServeItemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	 /**
	  * 技能设置查询服务项目
	  *
	  * @param cmLiveServeItem
	  * @return
	  */
	 @ApiOperation(value="技能设置查询", notes="技能设置")
	 @GetMapping(value = "/queryServeItemList")
	 public Result<List<CmLiveServeItem>> queryServeItemList(CmLiveServeItem cmLiveServeItem) {
		 QueryWrapper<CmLiveServeItem> queryWrapper = new QueryWrapper<>();
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 queryWrapper.eq("supplier_id", sysUser.getId());
		 List<CmLiveServeItem> pageList = cmLiveServeItemService.list(queryWrapper);
		 return Result.OK(pageList);
	 }

	/**
	 *   添加
	 *
	 * @param cmLiveServeItem
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_item-添加")
	@ApiOperation(value="cm_live_serve_item-添加", notes="cm_live_serve_item-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveServeItem cmLiveServeItem) {
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		cmLiveServeItem.setDelFlag(0);
		cmLiveServeItem.setSupplierId(sysUser.getId());
		cmLiveServeItemService.save(cmLiveServeItem);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmLiveServeItem
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_item-编辑")
	@ApiOperation(value="cm_live_serve_item-编辑", notes="cm_live_serve_item-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveServeItem cmLiveServeItem) {
		cmLiveServeItemService.updateById(cmLiveServeItem);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_item-通过id删除")
	@ApiOperation(value="cm_live_serve_item-通过id删除", notes="cm_live_serve_item-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveServeItemService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_live_serve_item-批量删除")
	@ApiOperation(value="cm_live_serve_item-批量删除", notes="cm_live_serve_item-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveServeItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_live_serve_item-通过id查询")
	@ApiOperation(value="cm_live_serve_item-通过id查询", notes="cm_live_serve_item-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveServeItem> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveServeItem cmLiveServeItem = cmLiveServeItemService.getById(id);
		if(cmLiveServeItem==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveServeItem);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveServeItem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveServeItem cmLiveServeItem) {
        return super.exportXls(request, cmLiveServeItem, CmLiveServeItem.class, "cm_live_serve_item");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmLiveServeItem.class);
    }

}
