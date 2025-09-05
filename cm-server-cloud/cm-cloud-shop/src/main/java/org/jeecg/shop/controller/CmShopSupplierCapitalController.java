package org.jeecg.shop.controller;

import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.shop.service.ICmShopSupplierCapitalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/shop/CmShopSupplierCapital")
@Slf4j
public class CmShopSupplierCapitalController {

    @Autowired
    private ICmShopSupplierCapitalService supplierCapitalService;

}
