package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.entity.*;
import org.jeecg.shop.service.*;
import org.jeecg.shop.vo.AllocationVo;
import org.jeecg.shop.vo.CancelServeOrderVo;
import org.jeecg.shop.vo.ServeFinishedVo;
import org.jeecg.shop.vo.ServeStartVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 服务单信息
 * @Author: jeecg-boot
 * @Date:   2024-09-14
 * @Version: V1.0
 */
@Api(tags="服务单信息")
@RestController
@RequestMapping("/shop/cmLiveOrdersServe")
@Slf4j
public class CmLiveOrdersServeController extends JeecgController<CmLiveOrdersServe, ICmLiveOrdersServeService> {
	@Autowired
	private ICmLiveOrdersServeService cmLiveOrdersServeService;
	 @Autowired
	 private ICmLiveServeProviderService cmLiveServeProviderService;
	 @Autowired
	 private ICmLiveStoreService cmLiveStoreService;
	 @Autowired
	 private ICmLiveOrdersService cmLiveOrdersService;


	/**
	 * 分页列表查询
	 *
	 * @param cmLiveOrdersServe
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "服务单信息-分页列表查询")
	@ApiOperation(value="服务单信息-分页列表查询", notes="服务单信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmLiveOrdersServe>> queryPageList(CmLiveOrdersServe cmLiveOrdersServe,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		String userId = "";
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		if(sysUser.getRoleCode().contains("supplier")){
			userId = sysUser.getId();
		}
		if(sysUser.getRoleCode().contains("storeUser")){
			LambdaQueryWrapper<CmLiveServeProvider> query = new LambdaQueryWrapper<CmLiveServeProvider>()
					.eq(CmLiveServeProvider::getUserId, sysUser.getId());
			CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(query);
			if (null != liveServeProvider){
				userId = liveServeProvider.getSupplierId();
			}
		}
		if(StringUtils.isNotEmpty(cmLiveOrdersServe.getOrderNo())){
			LambdaQueryWrapper<CmLiveOrders> query = new LambdaQueryWrapper<>();
			query.like(CmLiveOrders::getOrderNo, cmLiveOrdersServe.getOrderNo());
			CmLiveOrders cmLiveOrders = cmLiveOrdersService.getOne(query);
			cmLiveOrdersServe.setOrdersId(cmLiveOrders.getId());
		}
		Page<CmLiveOrdersServe> page = new Page<CmLiveOrdersServe>(pageNo, pageSize);
		IPage<CmLiveOrdersServe> pageList = cmLiveOrdersServeService.pageList(page, cmLiveOrdersServe,userId);
		for(CmLiveOrdersServe liveOrdersServe : pageList.getRecords()){
			LambdaQueryWrapper<CmLiveOrders> query = new LambdaQueryWrapper<>();
			query.inSql(CmLiveOrders::getId, liveOrdersServe.getOrdersId());
			CmLiveOrders cmLiveOrders = cmLiveOrdersService.getOne(query);
			liveOrdersServe.setOrderNo(cmLiveOrders.getOrderNo());
			liveOrdersServe.setServeItemName(cmLiveOrders.getServeItemName());
			liveOrdersServe.setServeTypeName(cmLiveOrders.getServeTypeName());
			if(StringUtils.isNotEmpty(liveOrdersServe.getInstitutionStaffId())){
				CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(liveOrdersServe.getInstitutionStaffId());
				if (null != cmLiveServeProvider){
					liveOrdersServe.setServeProviderName(cmLiveServeProvider.getName());
					LambdaQueryWrapper<CmLiveStore> query1 = new LambdaQueryWrapper<>();
					query1.inSql(CmLiveStore::getId, "SELECT store_id FROM cm_live_store_clerk WHERE user_id = '" + cmLiveServeProvider.getId() + "'");
					CmLiveStore cmLiveStore = cmLiveStoreService.getOne(query1);
					if (null != cmLiveStore){
						liveOrdersServe.setStoreName(cmLiveStore.getStoreName());
						liveOrdersServe.setStorePhone(cmLiveStore.getPhone());
					}
				}
			}
		}
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmLiveOrdersServe
	 * @return
	 */
	@AutoLog(value = "服务单信息-添加")
	@ApiOperation(value="服务单信息-添加", notes="服务单信息-添加")
	@RequiresPermissions("shop:cm_live_orders_serve:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmLiveOrdersServe cmLiveOrdersServe) {
		cmLiveOrdersServeService.save(cmLiveOrdersServe);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmLiveOrdersServe
	 * @return
	 */
	@AutoLog(value = "服务单信息-编辑")
	@ApiOperation(value="服务单信息-编辑", notes="服务单信息-编辑")
	@RequiresPermissions("shop:cm_live_orders_serve:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmLiveOrdersServe cmLiveOrdersServe) {
		cmLiveOrdersServeService.updateById(cmLiveOrdersServe);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "服务单信息-通过id删除")
	@ApiOperation(value="服务单信息-通过id删除", notes="服务单信息-通过id删除")
	@RequiresPermissions("shop:cm_live_orders_serve:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmLiveOrdersServeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "服务单信息-批量删除")
	@ApiOperation(value="服务单信息-批量删除", notes="服务单信息-批量删除")
	@RequiresPermissions("shop:cm_live_orders_serve:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmLiveOrdersServeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "服务单信息-通过id查询")
	@ApiOperation(value="服务单信息-通过id查询", notes="服务单信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmLiveOrdersServe> queryById(@RequestParam(name="id",required=true) String id) {
		CmLiveOrdersServe cmLiveOrdersServe = cmLiveOrdersServeService.getById(id);
		if(cmLiveOrdersServe==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmLiveOrdersServe);
	}


	 /**
	  * 通过订单id查询
	  *
	  * @param orderId
	  * @return
	  */
	 //@AutoLog(value = "服务单信息-通过id查询")
	 @ApiOperation(value="服务单信息-通过订单id查询", notes="服务单信息-通过订单id查询")
	 @GetMapping(value = "/queryByOrderId")
	 public Result<CmLiveOrdersServe> queryByOrderId(@RequestParam(name="orderId",required=true) String orderId) {
		 LambdaQueryWrapper<CmLiveOrdersServe> query = new LambdaQueryWrapper<>();
		 query.eq(CmLiveOrdersServe::getOrdersId, orderId);
		 CmLiveOrdersServe cmLiveOrdersServe = cmLiveOrdersServeService.getOne(query);
		 if(cmLiveOrdersServe != null){
			 CmLiveServeProvider cmLiveServeProvider = cmLiveServeProviderService.getById(cmLiveOrdersServe.getInstitutionStaffId());
			 cmLiveOrdersServe.setServeProviderName(cmLiveServeProvider.getName());
			 LambdaQueryWrapper<CmLiveStore> query1 = new LambdaQueryWrapper<>();
			 query1.inSql(CmLiveStore::getId, "SELECT store_id FROM cm_live_store_clerk WHERE user_id = '" + cmLiveServeProvider.getId() + "'");
			 CmLiveStore cmLiveStore = cmLiveStoreService.getOne(query1);
			 cmLiveOrdersServe.setStoreName(cmLiveStore.getStoreName());
			 cmLiveOrdersServe.setStorePhone(cmLiveStore.getPhone());
		 }
		 if(cmLiveOrdersServe==null) {
			 return Result.error("未找到对应数据");
		 }
		 return Result.OK(cmLiveOrdersServe);
	 }

    /**
    * 导出excel
    *
    * @param request
    * @param cmLiveOrdersServe
    */
    @RequiresPermissions("shop:cm_live_orders_serve:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmLiveOrdersServe cmLiveOrdersServe) {
        return super.exportXls(request, cmLiveOrdersServe, CmLiveOrdersServe.class, "服务单信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_live_orders_serve:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmLiveOrdersServe.class);
    }

	 /**
	  * 人员分配
	  *
	  * @return
	  */
	 @RequestMapping(value = "/allocation", method = RequestMethod.POST)
	 public Result allocation(@RequestBody AllocationVo allocationVo) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 cmLiveOrdersServeService.allocation(allocationVo.getSerceId(), sysUser.getId(), allocationVo.getServeUserId());
		 return Result.ok("分配成功");
	 }

	 /**
	  * 取消服务
	  *
	  * @return
	  */
	 @RequestMapping(value = "/cancel", method = RequestMethod.POST)
	 public Result cancel(@RequestBody CancelServeOrderVo cancelServeOrderVo) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
		 indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
		 CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
		 cmLiveOrdersServeService.cancelByProvider(cancelServeOrderVo, liveServeProvider.getId());
		 return Result.ok("取消成功");
	 }

	 /**
	  * 开始服务
	  * @param serveStartVo
	  * @return void
	  * @author hanbin
	  * @date 2024/9/27 16:16
	  */
	 @PostMapping("/start")
	 @ApiOperation("机构端开始服务")
	 public Result serveStart(@Validated @RequestBody ServeStartVo serveStartVo) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
		 indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
		 CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
		 cmLiveOrdersServeService.serveStart(serveStartVo, liveServeProvider.getId());
		 return Result.ok("操作成功");
	 }

	 /**
	  * 完成服务
	  * @return void
	  * @author hanbin
	  * @date 2024/9/27 16:16
	  */
	 @PostMapping("/finish")
	 @ApiOperation("机构端完成服务")
	 public Result finish(@RequestBody ServeFinishedVo serveFinishedVo) {
		 LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		 LambdaQueryWrapper<CmLiveServeProvider> indexQueryWrapper = new LambdaQueryWrapper<>();
		 indexQueryWrapper.eq(CmLiveServeProvider::getUserId, sysUser.getId());
		 CmLiveServeProvider liveServeProvider = cmLiveServeProviderService.getOne(indexQueryWrapper);
		 cmLiveOrdersServeService.serveFinished(serveFinishedVo, liveServeProvider.getId());
		 return Result.ok("操作成功");
	 }
}
