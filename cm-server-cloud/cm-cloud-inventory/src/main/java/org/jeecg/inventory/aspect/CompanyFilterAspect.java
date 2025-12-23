package org.jeecg.inventory.aspect;

import cn.hutool.system.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 公司过滤切面
 */
@Aspect
@Component
@Slf4j
public class CompanyFilterAspect {

    @Pointcut("@annotation(org.jeecg.inventory.annotation.DataIsolation)")
    public void controllerMethods() {
    }

    @Before("controllerMethods()")
    public void beforeController(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return;
        }

        Object dto = args[0];
        if (dto == null) {
            return;
        }

        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            return;
        }
        String userName = sysUser.getUsername();

        // 是否admin
        String roleCode = sysUser.getRoleCode();
        if (!StringUtils.isEmpty(roleCode)) {
            String[] roleArr = roleCode.split(",");
            long count = Arrays.stream(roleArr).filter(role -> role.equals("admin")).count();
            if (count > 0) {
                return;
            }
        }

        // setCreateBy
        Object[] joinPointArgs = joinPoint.getArgs();
        for (Object arg : joinPointArgs) {
            setCreatedByField(arg, userName);
        }
    }

    private void setCreatedByField(Object targetObject, String userName) {
        try {
            // 获取所有字段
            Field[] fields = targetObject.getClass().getDeclaredFields();
            for (Field field : fields) {
                if ("createBy".equalsIgnoreCase(field.getName())) {
                    // 允许修改私有字段
                    field.setAccessible(true);
                    // 为字段设置用户ID
                    field.set(targetObject, userName);
                    break;
                }
            }
        } catch (Exception e) {
            // 可以根据需要处理异常，例如日志记录
            e.printStackTrace();
        }
    }
}
