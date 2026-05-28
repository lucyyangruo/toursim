package org.jeecg;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.base.BaseMap;
import org.jeecg.common.constant.GlobalConstants;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * B2B 集采平台启动类
 */
@Slf4j
@SpringBootApplication(excludeName = {
        "org.apache.shiro.spring.boot.autoconfigure.ShiroAnnotationProcessorAutoConfiguration",
        "org.apache.shiro.spring.boot.autoconfigure.ShiroAutoConfiguration",
        "org.apache.shiro.spring.config.web.autoconfigure.ShiroWebAutoConfiguration",
        "org.apache.shiro.spring.config.web.autoconfigure.ShiroWebFilterConfiguration",
        "com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceAutoConfigure",
        "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
})
@EnableFeignClients(basePackages = {"org.jeecg"})
@MapperScan("org.jeecg.b2b.**.mapper")
@EnableScheduling
public class B2bCloudApplication extends SpringBootServletInitializer implements CommandLineRunner {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(B2bCloudApplication.class);
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext application = SpringApplication.run(B2bCloudApplication.class, args);
        log.info("\r\n" +
                "  ____  ____  ____      ____ _     _____  ___ ____  ____  \n" +
                " | __ )|___ \\| __ )    / ___| |   / _ \\ \\/ / __ )|  _ \\ \n" +
                " |  _ \\  __) |  _ \\   | |   | |  | | | \\  /|  _ \\| |_) |\n" +
                " | |_) |/ __/| |_) |  | |___| |__| |_| /  \\| |_) |  __/ \n" +
                " |____/|_____|____/    \\____|_____\\___/_/\\_\\____/|_|    \n" +
                "                                                            \n" +
                "B2B集采平台-启动成功  Port: 7015");
    }

    @Override
    public void run(String... args) {
        BaseMap params = new BaseMap();
        params.put(GlobalConstants.HANDLER_NAME, GlobalConstants.LODER_ROUDER_HANDLER);
        redisTemplate.convertAndSend(GlobalConstants.REDIS_TOPIC_NAME, params);
    }
}
