package com.hotel.config;

import com.hotel.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private AuthService authService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        logger.info("开始初始化系统数据...");
        
        authService.initAdminUser();
        
        logger.info("系统数据初始化完成！");
        logger.info("========================================");
        logger.info("默认管理员账号: admin");
        logger.info("默认密码: admin123");
        logger.info("========================================");
    }
}
