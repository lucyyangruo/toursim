package org.jeecg.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.SelectTreeModel;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.inventory.entity.CategoryTree;
import org.jeecg.inventory.entity.CmInventoryProductCategory;
import org.jeecg.inventory.params.CategoryTreeModel;
import org.jeecg.inventory.service.ICmInventoryProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
* @Description: 商品分类表
* @Author: jeecg-boot
* @Date:   2024-08-26
* @Version: V1.0
*/
@Api(tags="商品分类表")
@RestController
@RequestMapping("/inventory/cmInventoryProductCategory")
@Slf4j
public class CmInventoryProductCategoryController extends JeecgController<CmInventoryProductCategory, ICmInventoryProductCategoryService>{
   @Autowired
   private ICmInventoryProductCategoryService cmInventoryProductCategoryService;

   /**
    * 分页列表查询
    *
    * @param cmShopProductCategory
    * @param pageNo
    * @param pageSize
    * @param req
    * @return
    */
   //@AutoLog(value = "商品分类表-分页列表查询")
   @ApiOperation(value="商品分类表-分页列表查询", notes="商品分类表-分页列表查询")
   @GetMapping(value = "/rootList")
   public Result<IPage<CmInventoryProductCategory>> queryPageList(CmInventoryProductCategory cmShopProductCategory,
                                  @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
                                  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
                                  HttpServletRequest req) {
       String hasQuery = req.getParameter("hasQuery");
       if(hasQuery != null && "true".equals(hasQuery)){
           QueryWrapper<CmInventoryProductCategory> queryWrapper =  QueryGenerator.initQueryWrapper(cmShopProductCategory, req.getParameterMap());
           List<CmInventoryProductCategory> list = cmInventoryProductCategoryService.queryTreeListNoPage(queryWrapper);
           IPage<CmInventoryProductCategory> pageList = new Page<>(1, 10, list.size());
           pageList.setRecords(list);
           return Result.OK(pageList);
       }else{
           String parentId = cmShopProductCategory.getParentId();
           if (oConvertUtils.isEmpty(parentId)) {
               parentId = "0";
           }
           cmShopProductCategory.setParentId(null);
           LambdaQueryWrapper<CmInventoryProductCategory> queryWrapper = new LambdaQueryWrapper<>();
           if (oConvertUtils.isNotEmpty(cmShopProductCategory.getName())){
               queryWrapper.eq(CmInventoryProductCategory::getName, cmShopProductCategory.getName());
           }
           // 使用 eq 防止模糊查询
           queryWrapper.eq(CmInventoryProductCategory::getParentId, parentId);
           queryWrapper.orderByAsc(CmInventoryProductCategory::getSort);
           Page<CmInventoryProductCategory> page = new Page<CmInventoryProductCategory>(pageNo, pageSize);
           IPage<CmInventoryProductCategory> pageList = cmInventoryProductCategoryService.page(page, queryWrapper);
           return Result.OK(pageList);
       }
   }

    /**
     * 【vue3专用】加载节点的子数据
     *
     * @param pid
     * @return
     */
    @RequestMapping(value = "/loadTreeChildren", method = RequestMethod.GET)
    public Result<List<SelectTreeModel>> loadTreeChildren(@RequestParam(name = "pid") String pid) {
        Result<List<SelectTreeModel>> result = new Result<>();
        try {
            List<SelectTreeModel> ls = cmInventoryProductCategoryService.queryListByPid(pid);
            result.setResult(ls);
            result.setSuccess(true);
        } catch (Exception e) {
            e.printStackTrace();
            result.setMessage(e.getMessage());
            result.setSuccess(false);
        }
        return result;
    }

    /**
     * 【vue3专用】加载一级节点/如果是同步 则所有数据
     *
     * @param async
     * @param pcode
     * @return
     */
    @RequestMapping(value = "/loadTreeRoot", method = RequestMethod.GET)
    public Result<List<SelectTreeModel>> loadTreeRoot(@RequestParam(name = "async") Boolean async, @RequestParam(name = "pcode") String pcode) {
        Result<List<SelectTreeModel>> result = new Result<>();
        try {
            List<SelectTreeModel> ls = cmInventoryProductCategoryService.queryListByCode(pcode);
            if (!async) {
                loadAllChildren(ls);
            }
            result.setResult(ls);
            result.setSuccess(true);
        } catch (Exception e) {
            e.printStackTrace();
            result.setMessage(e.getMessage());
            result.setSuccess(false);
        }
        return result;
    }

    /**
     * 【vue3专用】递归求子节点 同步加载用到
     *
     * @param ls
     */
    private void loadAllChildren(List<SelectTreeModel> ls) {
        for (SelectTreeModel tsm : ls) {
            List<SelectTreeModel> temp = cmInventoryProductCategoryService.queryListByPid(tsm.getKey());
            if (temp != null && temp.size() > 0) {
                tsm.setChildren(temp);
                loadAllChildren(temp);
            }
        }
    }

    /**
     * 获取子数据
     * @param cmShopProductCategory
     * @param req
     * @return
     */
   //@AutoLog(value = "商品分类表-获取子数据")
   @ApiOperation(value="商品分类表-获取子数据", notes="商品分类表-获取子数据")
   @GetMapping(value = "/childList")
   public Result<IPage<CmInventoryProductCategory>> queryPageList(CmInventoryProductCategory cmShopProductCategory,HttpServletRequest req) {
       QueryWrapper<CmInventoryProductCategory> queryWrapper = QueryGenerator.initQueryWrapper(cmShopProductCategory, req.getParameterMap());
       List<CmInventoryProductCategory> list = cmInventoryProductCategoryService.list(queryWrapper);
       IPage<CmInventoryProductCategory> pageList = new Page<>(1, 10, list.size());
       pageList.setRecords(list);
       return Result.OK(pageList);
   }

   /**
     * 批量查询子节点
     * @param parentIds 父ID（多个采用半角逗号分割）
     * @return 返回 IPage
     * @param parentIds
     * @return
     */
   //@AutoLog(value = "商品分类表-批量获取子数据")
   @ApiOperation(value="商品分类表-批量获取子数据", notes="商品分类表-批量获取子数据")
   @GetMapping("/getChildListBatch")
   public Result getChildListBatch(@RequestParam("parentIds") String parentIds) {
       try {
           QueryWrapper<CmInventoryProductCategory> queryWrapper = new QueryWrapper<>();
           List<String> parentIdList = Arrays.asList(parentIds.split(","));
           queryWrapper.in("parent_id", parentIdList);
           List<CmInventoryProductCategory> list = cmInventoryProductCategoryService.list(queryWrapper);
           IPage<CmInventoryProductCategory> pageList = new Page<>(1, 10, list.size());
           pageList.setRecords(list);
           return Result.OK(pageList);
       } catch (Exception e) {
           log.error(e.getMessage(), e);
           return Result.error("批量查询子节点失败：" + e.getMessage());
       }
   }

   /**
    *   添加
    *
    * @param cmShopProductCategory
    * @return
    */
   @AutoLog(value = "商品分类表-添加")
   @ApiOperation(value="商品分类表-添加", notes="商品分类表-添加")
   @RequiresPermissions("shop:cm_shop_product_category:add")
   @PostMapping(value = "/add")
   public Result<String> add(@RequestBody CmInventoryProductCategory cmShopProductCategory) {
       cmShopProductCategory.setDelFlag(CommonConstant.DEL_FLAG_0);
       cmInventoryProductCategoryService.addCmInventoryProductCategory(cmShopProductCategory);
       return Result.OK("添加成功！");
   }

   /**
    *  编辑
    *
    * @param cmShopProductCategory
    * @return
    */
   @AutoLog(value = "商品分类表-编辑")
   @ApiOperation(value="商品分类表-编辑", notes="商品分类表-编辑")
   @RequiresPermissions("shop:cm_shop_product_category:edit")
   @RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
   public Result<String> edit(@RequestBody CmInventoryProductCategory cmShopProductCategory) {
       cmInventoryProductCategoryService.updateCmInventoryProductCategory(cmShopProductCategory);
       return Result.OK("编辑成功!");
   }

   /**
    *   通过id删除
    *
    * @param id
    * @return
    */
   @AutoLog(value = "商品分类表-通过id删除")
   @ApiOperation(value="商品分类表-通过id删除", notes="商品分类表-通过id删除")
   @RequiresPermissions("shop:cm_shop_product_category:delete")
   @DeleteMapping(value = "/delete")
   public Result<String> delete(@RequestParam(name="id",required=true) String id) {
       cmInventoryProductCategoryService.deleteCmInventoryProductCategory(id);
       return Result.OK("删除成功!");
   }

   /**
    *  批量删除
    *
    * @param ids
    * @return
    */
   @AutoLog(value = "商品分类表-批量删除")
   @ApiOperation(value="商品分类表-批量删除", notes="商品分类表-批量删除")
   @RequiresPermissions("shop:cm_shop_product_category:deleteBatch")
   @DeleteMapping(value = "/deleteBatch")
   public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
       this.cmInventoryProductCategoryService.removeByIds(Arrays.asList(ids.split(",")));
       return Result.OK("批量删除成功！");
   }

   /**
    * 通过id查询
    *
    * @param id
    * @return
    */
   //@AutoLog(value = "商品分类表-通过id查询")
   @ApiOperation(value="商品分类表-通过id查询", notes="商品分类表-通过id查询")
   @GetMapping(value = "/queryById")
   public Result<CmInventoryProductCategory> queryById(@RequestParam(name="id",required=true) String id) {
       CmInventoryProductCategory cmShopProductCategory = cmInventoryProductCategoryService.getById(id);
       if(cmShopProductCategory==null) {
           return Result.error("未找到对应数据");
       }
       return Result.OK(cmShopProductCategory);
   }

   /**
   * 导出excel
   *
   * @param request
   * @param cmShopProductCategory
   */
   @RequiresPermissions("shop:cm_shop_product_category:exportXls")
   @RequestMapping(value = "/exportXls")
   public ModelAndView exportXls(HttpServletRequest request, CmInventoryProductCategory cmShopProductCategory) {
       return super.exportXls(request, cmShopProductCategory, CmInventoryProductCategory.class, "商品分类表");
   }

   /**
     * 通过excel导入数据
   *
   * @param request
   * @param response
   * @return
   */
   @RequiresPermissions("shop:cm_shop_product_category:importExcel")
   @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
   public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
       return super.importExcel(request, response, CmInventoryProductCategory.class);
   }

   @GetMapping(value = "/queryCategoryTreeList")
   public Result<List<CategoryTree>> queryCategoryTreeList(@RequestParam(name = "type",required = false) String type) {
       return Result.OK(cmInventoryProductCategoryService.queryCategoryTreeList(type));
   }

    /**
     * 树结构
     */
    @GetMapping(value = "/getProductCategoryTreeList")
    public Result<List<CategoryTreeModel>> getProductCategoryTreeList(@RequestParam(name = "pid",required = false) String parentId, @RequestParam(name = "primaryKey", required = false) String primaryKey) {
        return Result.OK(cmInventoryProductCategoryService.getProductCategoryTreeList(parentId, primaryKey));
    }

    /*public Result<List<SysDepartTreeModel>> queryDepartTreeSync(@RequestParam(name = "pid", required = false) String parentId,@RequestParam(name = "ids", required = false) String ids, @RequestParam(name = "primaryKey", required = false) String primaryKey) {
        Result<List<SysDepartTreeModel>> result = new Result<>();
        try {
            List<SysDepartTreeModel> list = sysDepartService.queryTreeListByPid(parentId,ids, primaryKey);
            result.setResult(list);
            result.setSuccess(true);
        } catch (Exception e) {
            log.error(e.getMessage(),e);
            result.setSuccess(false);
            result.setMessage("查询失败");
        }
        return result;
    }*/

}
