package org.jeecg.shop.interceptor;

import org.springframework.stereotype.Component;
import feign.RequestInterceptor;
import feign.RequestTemplate;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * Created with IntelliJ IDEA.
 *
 * @Author: shi
 * @Date: 2025/09/12/16:06
 * @Description:
 */
@Component
public class FeignInterceptor implements RequestInterceptor {

    public void apply(RequestTemplate requestTemplate){
        // 从当前线程获取请求上下文对象
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if(null != requestAttributes) {
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes)requestAttributes;
            HttpServletRequest request = servletRequestAttributes.getRequest();
            // 从当前对象中获取请求头中的token
            String token = request.getHeader("token");
            // 将获取到的token加入到请求模板中
            requestTemplate.header("token", token);
        }
    }
}
