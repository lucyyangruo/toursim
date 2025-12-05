package org.jeecg.modules.system.sysConfig.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.system.sysConfig.entity.CmSysConfig;
import org.jeecg.modules.system.sysConfig.service.ICmSysConfigService;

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
 * @Description: 小程序配置
 * @Author: jeecg-boot
 * @Date: 2025-04-15
 * @Version: V1.0
 */
@Api(tags = "小程序配置")
@RestController
@RequestMapping("/sys/cmSysConfig")
@Slf4j
public class CmSysConfigController extends JeecgController<CmSysConfig, ICmSysConfigService> {
    @Autowired
    private ICmSysConfigService cmSysConfigService;

    @ApiOperation(value = "语音处理接口", notes = "语音处理接口")
    @GetMapping(value = "/voiceDeal")
    public Result<?> voiceDeal(String text) {
        return cmSysConfigService.voiceDeal(text);
    }

    /**
     * 分页列表查询
     *
     * @param cmSysConfig
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "小程序配置-分页列表查询")
    @ApiOperation(value = "小程序配置-分页列表查询", notes = "小程序配置-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<CmSysConfig>> queryPageList(CmSysConfig cmSysConfig,
                                                    @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                    HttpServletRequest req) {
        QueryWrapper<CmSysConfig> queryWrapper = QueryGenerator.initQueryWrapper(cmSysConfig, req.getParameterMap());
        Page<CmSysConfig> page = new Page<CmSysConfig>(pageNo, pageSize);
        IPage<CmSysConfig> pageList = cmSysConfigService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 分页列表查询
     *
     * @param cmSysConfig
     * @return
     */
    @ApiOperation(value = "小程序配置-获取json格式", notes = "小程序配置-获取json格式")
    @GetMapping(value = "/getConfigJson")
    public Result<IPage<CmSysConfig>> getConfigJson(CmSysConfig cmSysConfig) {
        QueryWrapper<CmSysConfig> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_flag", cmSysConfig.getRoleFlag());
        queryWrapper.orderByAsc("order_num");
        List<CmSysConfig> list = cmSysConfigService.list(queryWrapper);
        Map map = new HashMap<>();
        map.put("selected", 0);
        map.put("color", "#00000040");
        map.put("selectedColor", "#000000");
        map.put("list", list);
        String json = JSON.toJSONString(map);
        return Result.OK(json);
    }

    /**
     * 添加
     *
     * @param cmSysConfig
     * @return
     */
    @AutoLog(value = "小程序配置-添加")
    @ApiOperation(value = "小程序配置-添加", notes = "小程序配置-添加")
    @RequiresPermissions("sysConfig:cm_sys_config:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody CmSysConfig cmSysConfig) {
        cmSysConfigService.save(cmSysConfig);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param cmSysConfig
     * @return
     */
    @AutoLog(value = "小程序配置-编辑")
    @ApiOperation(value = "小程序配置-编辑", notes = "小程序配置-编辑")
    @RequiresPermissions("sysConfig:cm_sys_config:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody CmSysConfig cmSysConfig) {
        cmSysConfigService.updateById(cmSysConfig);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "小程序配置-通过id删除")
    @ApiOperation(value = "小程序配置-通过id删除", notes = "小程序配置-通过id删除")
    @RequiresPermissions("sysConfig:cm_sys_config:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        cmSysConfigService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "小程序配置-批量删除")
    @ApiOperation(value = "小程序配置-批量删除", notes = "小程序配置-批量删除")
    @RequiresPermissions("sysConfig:cm_sys_config:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.cmSysConfigService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "小程序配置-通过id查询")
    @ApiOperation(value = "小程序配置-通过id查询", notes = "小程序配置-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<CmSysConfig> queryById(@RequestParam(name = "id", required = true) String id) {
        CmSysConfig cmSysConfig = cmSysConfigService.getById(id);
        if (cmSysConfig == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(cmSysConfig);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param cmSysConfig
     */
    @RequiresPermissions("sysConfig:cm_sys_config:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CmSysConfig cmSysConfig) {
        return super.exportXls(request, cmSysConfig, CmSysConfig.class, "小程序配置");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("sysConfig:cm_sys_config:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CmSysConfig.class);
    }

    @GetMapping(value = "/querySysConfigTypeList")
    public Result<List<Map<String,Object>>> querySysConfigTypeList(@RequestParam(required = false)String roleFlag) {
		return Result.OK(cmSysConfigService.querySysConfigTypeList(roleFlag));
    }

    @GetMapping(value = "/queryRoleTreeList")
    public Result<List<Map<String,Object>>> queryRoleList(){
        return Result.OK(cmSysConfigService.queryRoleTreeList());
    }

    /**
     * 批量设置应用配置显示
     * @param ids
     * @return
     */
    @GetMapping(value = "/displayBatch")
    public Result<String> displayBatch(@RequestParam("ids") String ids) {
        List<String> idList = Arrays.asList(ids.split(","));
        List<CmSysConfig> configList = idList.stream().map(id -> {
            CmSysConfig config = new CmSysConfig();
            config.setId(id);
            config.setShowFlag(CommonConstant.SHOW_FLAG_NO);
            return config;
        }).collect(Collectors.toList());
        boolean display = cmSysConfigService.updateBatchById(configList);
        if (!display) {
            return Result.error("应用配置显示失败");
        }
        return Result.OK("应用配置显示成功");
    }

    /**
     * 批量设置应用配置隐藏
     * @param ids
     * @return
     */
    @GetMapping(value = "/hideBatch")
    public Result<String> hideBatch(@RequestParam("ids") String ids) {
        List<String> idList = Arrays.asList(ids.split(","));
        List<CmSysConfig> configList = idList.stream().map(id -> {
            CmSysConfig config = new CmSysConfig();
            config.setId(id);
            config.setShowFlag(CommonConstant.SHOW_FLAG_YES);
            return config;
        }).collect(Collectors.toList());
        boolean hide = cmSysConfigService.updateBatchById(configList);
        if (!hide) {
            return Result.error("应用配置隐藏失败");
        }
        return Result.OK("应用配置隐藏成功");
    }

}
