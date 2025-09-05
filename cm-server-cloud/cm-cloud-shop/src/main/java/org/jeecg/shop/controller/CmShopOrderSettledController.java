package org.jeecg.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.PermissionData;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.shop.entity.CmShopOrderSettled;
import org.jeecg.shop.service.ICmShopOrderSettledService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/shop/cmShopOrderSettled")
public class CmShopOrderSettledController {

    @Autowired
    private ICmShopOrderSettledService cmShopOrderSettledService;

    @GetMapping(value = "/list")
    @PermissionData(pageComponent = "business/shop/order/CmShopOrderList")
    public Result<IPage<CmShopOrderSettled>> queryPageList(CmShopOrderSettled cmShopOrderSettled,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,@RequestParam(name="pageSize", defaultValue="10") Integer pageSize) {
        return Result.OK(cmShopOrderSettledService.queryPageList(pageNo, pageSize,cmShopOrderSettled));
    }
}
