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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopSupplierAccount;
import org.jeecg.shop.service.ICmShopSupplierAccountService;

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
 * @Description: cm_shop_supplier_account
 * @Author: jeecg-boot
 * @Date:   2024-08-30
 * @Version: V1.0
 */
@Api(tags="cm_shop_supplier_account")
@RestController
@RequestMapping("/shop/cmShopSupplierAccount")
@Slf4j
public class CmShopSupplierAccountController extends JeecgController<CmShopSupplierAccount, ICmShopSupplierAccountService> {
	@Autowired
	private ICmShopSupplierAccountService cmShopSupplierAccountService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmShopSupplierAccount
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_account-分页列表查询")
	@ApiOperation(value="cm_shop_supplier_account-分页列表查询", notes="cm_shop_supplier_account-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopSupplierAccount>> queryPageList(CmShopSupplierAccount cmShopSupplierAccount,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopSupplierAccount> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplierAccount, req.getParameterMap());
		Page<CmShopSupplierAccount> page = new Page<CmShopSupplierAccount>(pageNo, pageSize);
		IPage<CmShopSupplierAccount> pageList = cmShopSupplierAccountService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmShopSupplierAccount
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_account-添加")
	@ApiOperation(value="cm_shop_supplier_account-添加", notes="cm_shop_supplier_account-添加")
	@RequiresPermissions("shop:cm_shop_supplier_account:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopSupplierAccount cmShopSupplierAccount) {
		cmShopSupplierAccountService.save(cmShopSupplierAccount);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmShopSupplierAccount
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_account-编辑")
	@ApiOperation(value="cm_shop_supplier_account-编辑", notes="cm_shop_supplier_account-编辑")
	@RequiresPermissions("shop:cm_shop_supplier_account:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopSupplierAccount cmShopSupplierAccount) {
		Boolean editSupplierAccount = cmShopSupplierAccountService.editSupplierAccount(cmShopSupplierAccount);
		if (!editSupplierAccount){
			return Result.error("编辑失败!");
		}
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_account-通过id删除")
	@ApiOperation(value="cm_shop_supplier_account-通过id删除", notes="cm_shop_supplier_account-通过id删除")
	@RequiresPermissions("shop:cm_shop_supplier_account:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopSupplierAccountService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_account-批量删除")
	@ApiOperation(value="cm_shop_supplier_account-批量删除", notes="cm_shop_supplier_account-批量删除")
	@RequiresPermissions("shop:cm_shop_supplier_account:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopSupplierAccountService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_account-通过id查询")
	@ApiOperation(value="cm_shop_supplier_account-通过id查询", notes="cm_shop_supplier_account-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopSupplierAccount> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopSupplierAccount cmShopSupplierAccount = cmShopSupplierAccountService.getById(id);
		if(cmShopSupplierAccount==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopSupplierAccount);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopSupplierAccount
    */
    @RequiresPermissions("shop:cm_shop_supplier_account:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopSupplierAccount cmShopSupplierAccount) {
        return super.exportXls(request, cmShopSupplierAccount, CmShopSupplierAccount.class, "cm_shop_supplier_account");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("shop:cm_shop_supplier_account:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmShopSupplierAccount.class);
    }

	@GetMapping(value = "/querySupplierAccount")
	public Result querySupplierAccount(){
		LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		CmShopSupplierAccount supplierAccount = cmShopSupplierAccountService.getOne(new LambdaQueryWrapper<CmShopSupplierAccount>()
				.eq(CmShopSupplierAccount::getSupplierId, sysUser.getId())
				.eq(CmShopSupplierAccount::getDelFlag, CommonConstant.DEL_FLAG_0));
		return Result.OK(supplierAccount);
	}

}
