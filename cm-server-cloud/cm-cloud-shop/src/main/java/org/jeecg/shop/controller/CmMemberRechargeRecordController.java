package org.jeecg.shop.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmMemberRechargeRecord;
import org.jeecg.shop.service.ICmMemberRechargeRecordService;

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
 * @Description: 会员充值记录表
 * @Author: jeecg-boot
 * @Date:   2025-11-17
 * @Version: V1.0
 */
@Api(tags="会员充值记录表")
@RestController
@RequestMapping("/shop/cmMemberRechargeRecord")
@Slf4j
public class CmMemberRechargeRecordController extends JeecgController<CmMemberRechargeRecord, ICmMemberRechargeRecordService> {
	@Autowired
	private ICmMemberRechargeRecordService cmMemberRechargeRecordService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmMemberRechargeRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "会员充值记录表-分页列表查询")
	@ApiOperation(value="会员充值记录表-分页列表查询", notes="会员充值记录表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmMemberRechargeRecord>> queryPageList(CmMemberRechargeRecord cmMemberRechargeRecord,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmMemberRechargeRecord> queryWrapper = QueryGenerator.initQueryWrapper(cmMemberRechargeRecord, req.getParameterMap());
		Page<CmMemberRechargeRecord> page = new Page<CmMemberRechargeRecord>(pageNo, pageSize);
		IPage<CmMemberRechargeRecord> pageList = cmMemberRechargeRecordService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmMemberRechargeRecord
	 * @return
	 */
	@AutoLog(value = "会员充值记录表-添加")
	@ApiOperation(value="会员充值记录表-添加", notes="会员充值记录表-添加")
	@RequiresPermissions("shop:cm_member_recharge_record:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmMemberRechargeRecord cmMemberRechargeRecord) {
		cmMemberRechargeRecordService.save(cmMemberRechargeRecord);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmMemberRechargeRecord
	 * @return
	 */
	@AutoLog(value = "会员充值记录表-编辑")
	@ApiOperation(value="会员充值记录表-编辑", notes="会员充值记录表-编辑")
	@RequiresPermissions("shop:cm_member_recharge_record:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmMemberRechargeRecord cmMemberRechargeRecord) {
		cmMemberRechargeRecordService.updateById(cmMemberRechargeRecord);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "会员充值记录表-通过id删除")
	@ApiOperation(value="会员充值记录表-通过id删除", notes="会员充值记录表-通过id删除")
	@RequiresPermissions("shop:cm_member_recharge_record:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmMemberRechargeRecordService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "会员充值记录表-批量删除")
	@ApiOperation(value="会员充值记录表-批量删除", notes="会员充值记录表-批量删除")
	@RequiresPermissions("shop:cm_member_recharge_record:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmMemberRechargeRecordService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "会员充值记录表-通过id查询")
	@ApiOperation(value="会员充值记录表-通过id查询", notes="会员充值记录表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmMemberRechargeRecord> queryById(@RequestParam(name="id",required=true) String id) {
		CmMemberRechargeRecord cmMemberRechargeRecord = cmMemberRechargeRecordService.getById(id);
		if(cmMemberRechargeRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmMemberRechargeRecord);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmMemberRechargeRecord
    */
    @RequiresPermissions("shop:cm_member_recharge_record:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmMemberRechargeRecord cmMemberRechargeRecord) {
        return super.exportXls(request, cmMemberRechargeRecord, CmMemberRechargeRecord.class, "会员充值记录表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_member_recharge_record:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmMemberRechargeRecord.class);
    }

}
