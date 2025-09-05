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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopSupplierAccount;
import org.jeecg.shop.entity.CmShopSupplierCash;
import org.jeecg.shop.service.ICmShopSupplierAccountService;
import org.jeecg.shop.service.ICmShopSupplierCashService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.shop.service.ICmShopSupplierService;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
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
 * @Description: cm_shop_supplier_cash
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Api(tags="cm_shop_supplier_cash")
@RestController
@RequestMapping("/shop/cmShopSupplierCash")
@Slf4j
public class CmShopSupplierCashController extends JeecgController<CmShopSupplierCash, ICmShopSupplierCashService> {
	@Autowired
	private ICmShopSupplierCashService cmShopSupplierCashService;

	@Autowired
	private ICmShopSupplierAccountService cmShopSupplierAccountService;

	 @Autowired
	 private ICmShopSupplierService cmShopSupplierService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmShopSupplierCash
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_cash-分页列表查询")
	@ApiOperation(value="cm_shop_supplier_cash-分页列表查询", notes="cm_shop_supplier_cash-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopSupplierCash>> queryPageList(CmShopSupplierCash cmShopSupplierCash,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopSupplierCash> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplierCash, req.getParameterMap());
		Page<CmShopSupplierCash> page = new Page<CmShopSupplierCash>(pageNo, pageSize);
		// 1、分页查询
		IPage<CmShopSupplierCash> pageList = cmShopSupplierCashService.page(page, queryWrapper);
		List<CmShopSupplierCash> pageListRecords = pageList.getRecords();
		// 2、查询账户信息
		if(pageListRecords!=null && pageListRecords.size()>0){
			for (CmShopSupplierCash pageListRecord : pageListRecords) {
				String supplierId = pageListRecord.getSupplierId();
				QueryWrapper<CmShopSupplierAccount> accountWrapper = new QueryWrapper<>();
				accountWrapper.eq("supplier_id", supplierId);
				CmShopSupplierAccount supplierAccount = cmShopSupplierAccountService.getOne(accountWrapper);
				pageListRecord.setSupplierAccount(supplierAccount);
			}
		}
		return Result.OK(pageList);
	}

	 /**
	  *   确认打款
	  *
	  * @param id
	  * @return
	  */
	 @AutoLog(value = "cm_shop_supplier_cash-确认打款")
	 @ApiOperation(value="cm_shop_supplier_cash-确认打款", notes="cm_shop_supplier_cash-确认打款")
	 @PostMapping(value = "/confirmPayment")
	 public Result<String> confirmPayment(@RequestParam(name="id",required=true) String id) {
		 if(cmShopSupplierCashService.confirmPayment(id)){
			 return Result.OK("审核成功！");
		 }else {
			 return Result.error("审核失败！");
		 }
	 }

	 /**
	  *   添加
	  *
	  * @param cmShopSupplierCash
	  * @return
	  */
	 @AutoLog(value = "cm_shop_supplier_cash-添加")
	 @ApiOperation(value="cm_shop_supplier_cash-添加", notes="cm_shop_supplier_cash-添加")
	 @PostMapping(value = "/add")
	 public Result<String> add(@RequestBody CmShopSupplierCash cmShopSupplierCash) {
		 cmShopSupplierCash.setDelFlag(0);
		 cmShopSupplierCashService.save(cmShopSupplierCash);
		 return Result.OK("添加成功！");
	 }
	
	/**
	 *  提现审核
	 *
	 * @param cmShopSupplierCash
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_cash-提现审核")
	@ApiOperation(value="cm_shop_supplier_cash-提现审核", notes="cm_shop_supplier_cash-提现审核")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopSupplierCash cmShopSupplierCash) {
		cmShopSupplierCashService.updateById(cmShopSupplierCash);
		Integer applyStatus = cmShopSupplierCash.getApplyStatus();
		//提现驳回:解冻分销商资金
		if(applyStatus == 30) {
			cmShopSupplierService.backFreezeMoney(cmShopSupplierCash.getSupplierId(), cmShopSupplierCash.getMoney());
		}

		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_cash-通过id删除")
	@ApiOperation(value="cm_shop_supplier_cash-通过id删除", notes="cm_shop_supplier_cash-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopSupplierCashService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_cash-批量删除")
	@ApiOperation(value="cm_shop_supplier_cash-批量删除", notes="cm_shop_supplier_cash-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopSupplierCashService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_cash-通过id查询")
	@ApiOperation(value="cm_shop_supplier_cash-通过id查询", notes="cm_shop_supplier_cash-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopSupplierCash> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopSupplierCash cmShopSupplierCash = cmShopSupplierCashService.getById(id);
		if(cmShopSupplierCash==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopSupplierCash);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopSupplierCash
    */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopSupplierCash cmShopSupplierCash) {
        return super.exportXls(request, cmShopSupplierCash, CmShopSupplierCash.class, "cm_shop_supplier_cash");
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
        return super.importExcel(request, response, CmShopSupplierCash.class);
    }

	@GetMapping(value = "/apply")
	public Result apply(@RequestParam Map<String,Object> paramMap){
		Boolean apply = cmShopSupplierCashService.apply(paramMap);
		if (!apply){
			Result.error("提现失败");
		}
		return Result.OK("提现成功");
	}

}
