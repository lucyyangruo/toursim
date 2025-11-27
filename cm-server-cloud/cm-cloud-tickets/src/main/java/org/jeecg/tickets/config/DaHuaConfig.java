package org.jeecg.tickets.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ticket.dahua")
@Data
public class DaHuaConfig {
    private String ip;
    private int port;
    private String user;
    private String pass;
}
