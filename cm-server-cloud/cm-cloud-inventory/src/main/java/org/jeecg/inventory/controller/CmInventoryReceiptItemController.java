package org.jeecg.inventory.controller;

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
import org.jeecg.inventory.entity.CmInventoryOrderItem;
import org.jeecg.inventory.entity.CmInventoryProductArchive;
import org.jeecg.inventory.entity.CmInventoryReceiptItem;
import org.jeecg.inventory.service.ICmInventoryOrderItemService;
import org.jeecg.inventory.service.ICmInventoryProductArchiveService;
import org.jeecg.inventory.service.ICmInventoryReceiptItemService;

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
 * @Description: cm_inventory_receipt_item
 * @Author: jeecg-boot
 * @Date:   2025-11-14
 * @Version: V1.0
 */
@Api(tags="cm_inventory_receipt_item")
@RestController
@RequestMapping("/inventory/cmInventoryReceiptItem")
@Slf4j
public class CmInventoryReceiptItemController extends JeecgController<CmInventoryReceiptItem, ICmInventoryReceiptItemService> {
	@Autowired
	private ICmInventoryReceiptItemService cmInventoryReceiptItemService;

	@Autowired
	private ICmInventoryOrderItemService cmInventoryOrderItemService;

	@Autowired
	private ICmInventoryProductArchiveService cmInventoryProductArchiveService;
	
	/**
	 * 分页列表查询
	 *
	 * @param cmInventoryReceiptItem
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_receipt_item-分页列表查询")
	@ApiOperation(value="cm_inventory_receipt_item-分页列表查询", notes="cm_inventory_receipt_item-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CmInventoryReceiptItem>> queryPageList(CmInventoryReceiptItem cmInventoryReceiptItem,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CmInventoryReceiptItem> queryWrapper = QueryGenerator.initQueryWrapper(cmInventoryReceiptItem, req.getParameterMap());
		Page<CmInventoryReceiptItem> page = new Page<CmInventoryReceiptItem>(pageNo, pageSize);
		IPage<CmInventoryReceiptItem> pageList = cmInventoryReceiptItemService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param cmInventoryReceiptItem
	 * @return
	 */
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CmInventoryReceiptItem cmInventoryReceiptItem) {
		cmInventoryReceiptItemService.save(cmInventoryReceiptItem);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param cmInventoryReceiptItem
	 * @return
	 */
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CmInventoryReceiptItem cmInventoryReceiptItem) {
		cmInventoryReceiptItemService.updateById(cmInventoryReceiptItem);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		cmInventoryReceiptItemService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.cmInventoryReceiptItemService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "cm_inventory_receipt_item-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CmInventoryReceiptItem> queryById(@RequestParam(name="id",required=true) String id) {
		CmInventoryReceiptItem cmInventoryReceiptItem = cmInventoryReceiptItemService.getById(id);
		if(cmInventoryReceiptItem==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(cmInventoryReceiptItem);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param cmInventoryReceiptItem
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmInventoryReceiptItem cmInventoryReceiptItem) {
        return super.exportXls(request, cmInventoryReceiptItem, CmInventoryReceiptItem.class, "cm_inventory_receipt_item");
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
        return super.importExcel(request, response, CmInventoryReceiptItem.class);
    }

	 /**
	  * 商品入库
	  *
	  * @param
	  * @param
	  * @return
	  */
	@PostMapping("/warehousing")
	public Result<?> warehousing(@RequestBody CmInventoryReceiptItem cmInventoryReceiptItem){
		cmInventoryReceiptItemService.warehousing(cmInventoryReceiptItem);
		return Result.OK("入库完成");
	}


	@GetMapping("/getAllItem")
	public Result<?> getAllItem(String receiptId){
		List<CmInventoryReceiptItem> list = cmInventoryReceiptItemService.list(new QueryWrapper<CmInventoryReceiptItem>().lambda().eq(CmInventoryReceiptItem::getReceiptId, receiptId));
		list.forEach(e->{
			CmInventoryOrderItem one = cmInventoryOrderItemService.getOne(new QueryWrapper<CmInventoryOrderItem>().lambda().eq(CmInventoryOrderItem::getOrderId, e.getOrderId())
					.eq(CmInventoryOrderItem::getProductId, e.getProductId()));
			e.setUnitPrice(one.getUnitPrice());
			CmInventoryProductArchive byId = cmInventoryProductArchiveService.getById(e.getProductId());
			e.setProductName(byId.getProductName());
		});
		return Result.OK(list);
	}

}
