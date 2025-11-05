package org.jeecg;


import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.base.BaseMap;
import org.jeecg.common.constant.GlobalConstants;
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
 * 生活服务系统启动类
 */
@Slf4j
@SpringBootApplication
@EnableFeignClients(basePackages = {"org.jeecg"})
@EnableScheduling
public class InventoryCloudApplication extends SpringBootServletInitializer implements CommandLineRunner {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(InventoryCloudApplication.class);
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext application = SpringApplication.run(InventoryCloudApplication.class, args);
        log.info("\r\n" +
                " ██ ████     ██ ██      ██ ████████ ████     ██ ██████████   ███████   ███████   ██    ██\n" +
                "░██░██░██   ░██░██     ░██░██░░░░░ ░██░██   ░██░░░░░██░░░   ██░░░░░██ ░██░░░░██ ░░██  ██ \n" +
                "░██░██░░██  ░██░██     ░██░██      ░██░░██  ░██    ░██     ██     ░░██░██   ░██  ░░████  \n" +
                "░██░██ ░░██ ░██░░██    ██ ░███████ ░██ ░░██ ░██    ░██    ░██      ░██░███████    ░░██   \n" +
                "░██░██  ░░██░██ ░░██  ██  ░██░░░░  ░██  ░░██░██    ░██    ░██      ░██░██░░░██     ░██   \n" +
                "░██░██   ░░████  ░░████   ░██      ░██   ░░████    ░██    ░░██     ██ ░██  ░░██    ░██   \n" +
                "░██░██    ░░███   ░░██    ░████████░██    ░░███    ░██     ░░███████  ░██   ░░██   ░██   \n" +
                "░░ ░░      ░░░     ░░     ░░░░░░░░ ░░      ░░░     ░░       ░░░░░░░   ░░     ░░    ░░    \n" +
                "                                                                    " + "进销存系统-启动成功");
    }

    /**
     * 启动的时候，触发下gateway网关刷新
     *
     * 解决： 先启动gateway后启动服务，Swagger接口文档访问不通的问题
     * @param args
     */
    @Override
    public void run(String... args) {
        BaseMap params = new BaseMap();
        params.put(GlobalConstants.HANDLER_NAME, GlobalConstants.LODER_ROUDER_HANDLER);
        //刷新网关
        redisTemplate.convertAndSend(GlobalConstants.REDIS_TOPIC_NAME, params);
    }
}
