package org.jeecg.demand.controller;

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
import org.jeecg.demand.entity.CmDemandContract;
import org.jeecg.demand.service.ICmDemandContractService;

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
 * @Description: 合同
 * @Author: jeecg-boot
 * @Date:   2025-09-08
 * @Version: V1.0
 */
@Api(tags="合同")
@RestController
@RequestMapping("/demand/cmDemandContract")
@Slf4j
public class CmDemandContractController extends JeecgController<CmDemandContract, ICmDemandContractService> {
	@Autowired
	private ICmDemandContractService cmDemandContractService;

	/**
	 * 分页列表查询
	 *
	 * @param cmDemandContract
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "合同-分页列表查询")
	@ApiOperation(value="合同-分页列表查询", notes="合同-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmDemandContract>> queryPageList(CmDemandContract cmDemandContract,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmDemandContract> queryWrapper = QueryGenerator.initQueryWrapper(cmDemandContract, req.getParameterMap());
		Page<CmDemandContract> page = new Page<CmDemandContract>(pageNo, pageSize);
		IPage<CmDemandContract> pageList = cmDemandContractService.page(page, queryWrapper);
		return Result.OK(pageList);
	}

	/**
	 *   添加
	 *
	 * @param cmDemandContract
	 * @return
	 */
	@AutoLog(value = "合同-添加")
	@ApiOperation(value="合同-添加", notes="合同-添加")
	@RequiresPermissions("demand:cm_demand_contract:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmDemandContract cmDemandContract) {
		cmDemandContractService.save(cmDemandContract);
		return Result.OK("添加成功！");
	}

	/**
	 *  编辑
	 *
	 * @param cmDemandContract
	 * @return
	 */
	@AutoLog(value = "合同-编辑")
	@ApiOperation(value="合同-编辑", notes="合同-编辑")
	@RequiresPermissions("demand:cm_demand_contract:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmDemandContract cmDemandContract) {
		cmDemandContractService.updateById(cmDemandContract);
		return Result.OK("编辑成功!");
	}

	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "合同-通过id删除")
	@ApiOperation(value="合同-通过id删除", notes="合同-通过id删除")
	@RequiresPermissions("demand:cm_demand_contract:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmDemandContractService.removeById(id);
		return Result.OK("删除成功!");
	}

	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "合同-批量删除")
	@ApiOperation(value="合同-批量删除", notes="合同-批量删除")
	@RequiresPermissions("demand:cm_demand_contract:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmDemandContractService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "合同-通过id查询")
	@ApiOperation(value="合同-通过id查询", notes="合同-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmDemandContract> queryById(@RequestParam(name="id",required=true) String id) {
		CmDemandContract cmDemandContract = cmDemandContractService.getById(id);
		if(cmDemandContract==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmDemandContract);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmDemandContract
    */
    @RequiresPermissions("demand:cm_demand_contract:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmDemandContract cmDemandContract) {
        return super.exportXls(request, cmDemandContract, CmDemandContract.class, "合同");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("demand:cm_demand_contract:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmDemandContract.class);
    }

}
