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
import org.jeecg.shop.entity.CmShopSupplierServiceSecurity;
import org.jeecg.shop.service.ICmShopSupplierServiceSecurityService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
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
 * @Description: cm_shop_supplier_service_security
 * @Author: jeecg-boot
 * @Date:   2024-08-28
 * @Version: V1.0
 */
@Api(tags="cm_shop_supplier_service_security")
@RestController
@RequestMapping("/shop/cmShopSupplierServiceSecurity")
@Slf4j
public class CmShopSupplierServiceSecurityController extends JeecgController<CmShopSupplierServiceSecurity, ICmShopSupplierServiceSecurityService> {
	@Autowired
	private ICmShopSupplierServiceSecurityService cmShopSupplierServiceSecurityService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmShopSupplierServiceSecurity
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_service_security-分页列表查询")
	@ApiOperation(value="cm_shop_supplier_service_security-分页列表查询", notes="cm_shop_supplier_service_security-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmShopSupplierServiceSecurity>> queryPageList(CmShopSupplierServiceSecurity cmShopSupplierServiceSecurity,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmShopSupplierServiceSecurity> queryWrapper = QueryGenerator.initQueryWrapper(cmShopSupplierServiceSecurity, req.getParameterMap());
		Page<CmShopSupplierServiceSecurity> page = new Page<CmShopSupplierServiceSecurity>(pageNo, pageSize);
		IPage<CmShopSupplierServiceSecurity> pageList = cmShopSupplierServiceSecurityService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmShopSupplierServiceSecurity
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_security-添加")
	@ApiOperation(value="cm_shop_supplier_service_security-添加", notes="cm_shop_supplier_service_security-添加")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmShopSupplierServiceSecurity cmShopSupplierServiceSecurity) {
		cmShopSupplierServiceSecurity.setDelFlag("0");
		cmShopSupplierServiceSecurityService.save(cmShopSupplierServiceSecurity);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmShopSupplierServiceSecurity
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_security-编辑")
	@ApiOperation(value="cm_shop_supplier_service_security-编辑", notes="cm_shop_supplier_service_security-编辑")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmShopSupplierServiceSecurity cmShopSupplierServiceSecurity) {
		cmShopSupplierServiceSecurityService.updateById(cmShopSupplierServiceSecurity);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_security-通过id删除")
	@ApiOperation(value="cm_shop_supplier_service_security-通过id删除", notes="cm_shop_supplier_service_security-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmShopSupplierServiceSecurityService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "cm_shop_supplier_service_security-批量删除")
	@ApiOperation(value="cm_shop_supplier_service_security-批量删除", notes="cm_shop_supplier_service_security-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmShopSupplierServiceSecurityService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_shop_supplier_service_security-通过id查询")
	@ApiOperation(value="cm_shop_supplier_service_security-通过id查询", notes="cm_shop_supplier_service_security-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmShopSupplierServiceSecurity> queryById(@RequestParam(name="id",required=true) String id) {
		CmShopSupplierServiceSecurity cmShopSupplierServiceSecurity = cmShopSupplierServiceSecurityService.getById(id);
		if(cmShopSupplierServiceSecurity==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmShopSupplierServiceSecurity);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmShopSupplierServiceSecurity
    */

    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmShopSupplierServiceSecurity cmShopSupplierServiceSecurity) {
        return super.exportXls(request, cmShopSupplierServiceSecurity, CmShopSupplierServiceSecurity.class, "cm_shop_supplier_service_security");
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
        return super.importExcel(request, response, CmShopSupplierServiceSecurity.class);
    }

}
