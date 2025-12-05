package org.jeecg.demand.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.demand.entity.CmDemandActivity;
import org.jeecg.demand.entity.CmDemandDemand;
import org.jeecg.demand.params.CandidatesSubmitParams;
import org.jeecg.demand.params.CmDemandDemandParam;
import org.jeecg.demand.params.candidateParam;
import org.jeecg.demand.service.ICmDemandActivityService;
import org.jeecg.demand.service.ICmDemandDemandService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

 /**
 * @Description: 需求
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="需求")
@RestController
@RequestMapping("/demand/cmDemandDemand")
@Slf4j
public class CmDemandDemandController extends JeecgController<CmDemandDemand, ICmDemandDemandService> {
	@Autowired
	private ICmDemandDemandService cmDemandDemandService;
	 @Resource
	 private ICmDemandActivityService activityService;

	 /**
	  * 活动列表
	  */
	 @ApiOperation(value="需求-活动列表", notes="需求-活动列表")
	 @GetMapping(value = "/activityList")
	 public Result<List<CmDemandActivity>> getActivityList() {
		 return cmDemandDemandService.getActivityList();
	 }


	/**
	 * 分页列表查询
	 *
	 * @param cmDemandDemand
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "需求-分页列表查询")
	@ApiOperation(value="需求-分页列表查询", notes="需求-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandDemandParam>> queryPageList(CmDemandDemand cmDemandDemand,
															@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
															@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
															HttpServletRequest req) {
		return cmDemandDemandService.selectList(cmDemandDemand, pageNo, pageSize);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandDemand
	 * @return
	 */
	@AutoLog(value = "需求-添加")
	@ApiOperation(value="需求-添加", notes="需求-添加")
	@RequiresPermissions("demand:cm_demand_demand:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandDemand cmDemandDemand) {
		String activityId = cmDemandDemand.getActivityId();
		CmDemandActivity activity = activityService.getById(activityId);
		Date startDate = activity.getStartDate();
		Date endDate = activity.getEndDate();
		Date demandStartDate = cmDemandDemand.getStartDate();
		Date demandEndDate = cmDemandDemand.getEndDate();
		// 判断当前时间是否在开始结束时间之内
		if (!DateUtils.isDemandWithinActivity(startDate, endDate, demandStartDate, demandEndDate)) {
			return Result.error("所选时间不在活动时间范围内！");
		}
		// 判断当前时间是否在需求开始结束时间之内
		/*if (!DateUtils.isCurrentTimeInRange(demandStartDate, demandEndDate)) {
			return Result.error("当前时间不在需求时间范围内！");
		}*/
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		cmDemandDemand.setPublisher(sysUser.getId());
		cmDemandDemand.setApprovalStatus("1");  // 待审核
		cmDemandDemand.setDelFlag(0);
//         cmDemandDemand.setDemandState("1");
		cmDemandDemandService.save(cmDemandDemand);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandDemand
	 * @return
	 */
	@AutoLog(value = "需求-编辑")
	@ApiOperation(value="需求-编辑", notes="需求-编辑")
	@RequiresPermissions("demand:cm_demand_demand:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandDemand cmDemandDemand) {
		String activityId = cmDemandDemand.getActivityId();
		CmDemandActivity activity = activityService.getById(activityId);
		Date startDate = activity.getStartDate();
		Date endDate = activity.getEndDate();
		Date demandStartDate = cmDemandDemand.getStartDate();
		Date demandEndDate = cmDemandDemand.getEndDate();
		// 判断当前时间是否在开始结束时间之内
		if (!DateUtils.isDemandWithinActivity(startDate, endDate, demandStartDate, demandEndDate)) {
			return Result.error("所选时间不在活动时间范围内！");
		}
		// 判断当前时间是否在需求开始结束时间之内
		/*if (!DateUtils.isCurrentTimeInRange(demandStartDate, demandEndDate)) {
			return Result.error("当前时间不在需求时间范围内！");
		}*/
		return cmDemandDemandService.update(cmDemandDemand);
		// return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "需求-通过id删除")
	@ApiOperation(value="需求-通过id删除", notes="需求-通过id删除")
	@RequiresPermissions("demand:cm_demand_demand:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		return cmDemandDemandService.remove(id);
		// return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "需求-批量删除")
	@ApiOperation(value="需求-批量删除", notes="需求-批量删除")
//	@RequiresPermissions("demand:cm_demand_demand:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		return this.cmDemandDemandService.removeBatch(Arrays.asList(ids.split(",")));
		// return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "需求-通过id查询")
	@ApiOperation(value="需求-通过id查询", notes="需求-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandDemand> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandDemand cmDemandDemand = cmDemandDemandService.getById(id);
		if(cmDemandDemand==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandDemand);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandDemand
    */
    @RequiresPermissions("demand:cm_demand_demand:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandDemand cmDemandDemand) {
        return super.exportXls(request, cmDemandDemand, CmDemandDemand.class, "需求");
    }

	 /**
	  * 下载模板
	  *
	  * @param request
	  */
	 @RequiresPermissions("demand:cm_demand_demand:importExcel")
	 @RequestMapping(value = "/downloadXls")
	 public ModelAndView downloadXls(HttpServletRequest request, CmDemandDemand cmDemandDemand) {
		 return super.exportExcelTemplet(request, cmDemandDemand, CmDemandDemand.class);
	 }

	 /**
	  * 通过excel导入数据
	  *
	  * @param request
	  * @param response
	  * @return
	  */
    @RequiresPermissions("demand:cm_demand_demand:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandDemand.class);
    }

	 /**
	  * 审批需求
	  */
	 @AutoLog(value = "需求-审批")
	 @ApiOperation(value="需求-审批", notes="需求-审批")
	 @RequiresPermissions("demand:cm_demand_demand:approval")
	 @RequestMapping(value = "/approval", method = {RequestMethod.PUT,RequestMethod.POST})
	 public Result<String> approval(@RequestBody CmDemandDemand cmDemandDemand) {
		 return cmDemandDemandService.approval(cmDemandDemand);
		 // return Result.OK("审批成功!");
	 }

	 /**
	  * 定时更新需求状态
	  */
	 @ApiOperation(value="更新状态", notes="更新状态")
	 @PutMapping("/updateDemandStatus")
	 public Result<String> updateDemandStatus() {
		 return cmDemandDemandService.updateDemandStatus();
	 }

	 /**
	  * 获取候选列表
	  */
	 @ApiOperation(value="获取候选列表", notes="获取候选列表")
	 @GetMapping("/getCandidateList")
	 public Result<?> getCandidateList(@RequestParam("demandId") String demandId) {
		 return cmDemandDemandService.getCandidateList(demandId);
	 }

	 /**
	  * 候选提交
	  */
	 @ApiOperation(value="候选提交", notes="候选提交")
	 @PostMapping("/supplierSubmit")
	 public Result<String> candidateSubmit(@RequestBody candidateParam param) {
		 return cmDemandDemandService.candidateSubmit(param);
	 }

	 /**
	  * 候选确认
	  */
	 @ApiOperation(value="候选确认", notes="候选确认")
	 @GetMapping("/confirmSupplier")
	 public Result<?> confirmSupplier(String demandId) {
		 return cmDemandDemandService.confirmSupplier(demandId);
	 }

	 /**
	  * 合同 需求下拉列表
	  */
	 @ApiOperation(value="需求下拉列表", notes="需求下拉列表")
     @GetMapping("/queryDemandList")
     public Result<?> queryDemandList() {
		 return cmDemandDemandService.queryDemandList();
	 }

	 /**
	  * 提交中选
	  */
	 @ApiOperation(value="提交中选", notes="提交中选")
	 @PostMapping("/submitCandidates")
	 public Result<?> submitCandidates(@RequestBody CandidatesSubmitParams candidatesSubmitParams) {
		 return cmDemandDemandService.submitCandidates(candidatesSubmitParams);
	 }

	 /**
	  * 消息推送
	  */
	 @ApiOperation(value="后台消息推送", notes="后台消息推送")
	 @GetMapping("/demandPushMsg")
	 public Result<?> demandPushMsg() {
		 return cmDemandDemandService.demandPushMsg();
	 }

	 /**
	  * 小程序消息推送
	  */
	 @ApiOperation(value="小程序消息推送", notes="小程序消息推送")
	 @GetMapping("/miniDemandPushMsg")
	 public Result<?> miniDemandPushMsg() {
		 return cmDemandDemandService.miniDemandPushMsg();
	 }

 }
