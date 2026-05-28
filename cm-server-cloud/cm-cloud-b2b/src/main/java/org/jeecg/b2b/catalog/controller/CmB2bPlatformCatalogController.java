package org.jeecg.b2b.catalog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.b2b.catalog.entity.CmB2bPlatformCatalog;
import org.jeecg.b2b.catalog.service.ICmB2bPlatformCatalogService;
import org.jeecg.b2b.catalog.vo.CatalogAddVO;
import org.jeecg.b2b.catalog.vo.CatalogAdminVO;
import org.jeecg.b2b.catalog.vo.CatalogStoreVO;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Api(tags = "B2B-平台商品目录")
@RestController
@RequestMapping("/b2b/catalog")
@Slf4j
public class CmB2bPlatformCatalogController {

    @Autowired
    private ICmB2bPlatformCatalogService catalogService;

    /**
     * 新增目录商品
     * 预期权限：管理员
     */
    @ApiOperation(value = "新增平台目录商品（含阶梯价）")
    @RequiresPermissions("b2b:catalog:add")
    @PostMapping("/add")
    public Result<String> add(@RequestBody CatalogAddVO vo) {
        String id = catalogService.add(vo);
        return Result.OK(id);
    }

    /**
     * 编辑目录商品
     * 预期权限：管理员
     */
    @ApiOperation(value = "编辑平台目录商品（阶梯价全量替换）")
    @RequiresPermissions("b2b:catalog:edit")
    @PutMapping("/edit")
    public Result<String> edit(@RequestBody CatalogAddVO vo) {
        catalogService.edit(vo);
        return Result.OK("编辑成功");
    }

    /**
     * 上下架操作
     * 预期权限：管理员
     */
    @ApiOperation(value = "上/下架目录商品")
    @RequiresPermissions("b2b:catalog:shelf")
    @PutMapping("/shelf/{id}")
    public Result<String> shelf(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Integer status = (Integer) body.get("status");
        String remark = (String) body.get("remark");
        catalogService.shelf(id, status, remark);
        return Result.OK("操作成功");
    }

    /**
     * 门店侧列表（仅上架商品，不含敏感价格）
     * 预期权限：门店
     */
    @ApiOperation(value = "门店侧商品目录列表（仅上架）")
    @RequiresPermissions("b2b:catalog:list")
    @GetMapping("/list")
    public Result<IPage<CatalogStoreVO>> listForStore(CmB2bPlatformCatalog query,
                                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CmB2bPlatformCatalog> page = new Page<>(pageNo, pageSize);
        return Result.OK(catalogService.listForStore(query, page));
    }

    /**
     * 门店侧商品详情
     * 预期权限：门店
     */
    @ApiOperation(value = "门店侧商品目录详情")
    @RequiresPermissions("b2b:catalog:detail")
    @GetMapping("/detail/{id}")
    public Result<CatalogStoreVO> detail(@PathVariable String id) {
        return Result.OK(catalogService.detailForStore(id));
    }

    /**
     * 管理员侧列表（含供应商价格和利润空间）
     * 预期权限：管理员
     */
    @ApiOperation(value = "管理员侧商品目录列表（含敏感价格）")
    @RequiresPermissions("b2b:catalog:adminList")
    @GetMapping("/admin/list")
    public Result<IPage<CatalogAdminVO>> listForAdmin(CmB2bPlatformCatalog query,
                                                       @RequestParam(defaultValue = "1") Integer pageNo,
                                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<CmB2bPlatformCatalog> page = new Page<>(pageNo, pageSize);
        return Result.OK(catalogService.listForAdmin(query, page));
    }
}
