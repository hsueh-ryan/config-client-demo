package com.ryan.configclientdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Config Client 啟動類別
 *
 * === 與 Config Server 的差異 ===
 *
 * Config Server 需要 @EnableConfigServer 來啟用伺服器功能，
 * 但 Config Client 不需要任何額外註解！
 *
 * 只要在 pom.xml 加入 spring-cloud-starter-config 依賴，
 * 並在 application.yml 設定 spring.config.import，
 * Spring Boot 就會自動在啟動時向 Config Server 拉取配置。
 *
 * === 啟動流程 ===
 * 1. Spring Boot 讀取本地的 application.yml
 * 2. 發現 spring.config.import = configserver:http://localhost:8888
 * 3. 根據 spring.application.name = "order-service" 和 profiles.active = "dev"
 * 4. 向 Config Server 發送 GET /order-service/dev
 * 5. Config Server 回傳配置（合併 application.yml + order-service.yml + order-service-dev.yml）
 * 6. Client 套用這些配置，完成啟動
 */
@SpringBootApplication
public class ConfigClientDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigClientDemoApplication.class, args);
    }

}
