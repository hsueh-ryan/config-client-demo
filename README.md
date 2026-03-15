# 🖥️ Config Client Demo — 使用指南

> 本專案是 Spring Cloud Config **Client** 端的範例，
> 用於示範如何從 [Config Server](../config-server-demo2/) 拉取配置。

---

## 📁 專案結構

```
config-client-demo/
├── pom.xml                                        ← Maven 依賴（spring-cloud-starter-config）
├── src/main/resources/
│   └── application.yml                            ← 連接 Config Server 的設定
└── src/main/java/com/ryan/configclientdemo/
    ├── ConfigClientDemoApplication.java            ← 啟動類別（不需要額外註解）
    ├── config/
    │   └── OrderProperties.java                   ← @ConfigurationProperties 範例
    └── controller/
        └── OrderConfigController.java             ← 展示配置讀取的 REST API
```

---

## 🚀 啟動步驟

### 1. 先啟動 Config Server（Port 8888）

```bash
cd /Users/hsueh/IdeaProjects/config-server-demo2
./mvnw spring-boot:run
```

等待看到 `Tomcat started on port 8888` 再繼續。

### 2. 再啟動 Config Client（Port 8081）

```bash
cd /Users/hsueh/IdeaProjects/config-client-demo
./mvnw spring-boot:run
```

> ⚠️ **必須先啟動 Config Server！** Client 啟動時會連接 Config Server 拉取配置，
> 如果 Server 未啟動，Client 會啟動失敗。

### 3. 測試 API

```bash
# 方式一：@Value 注入的配置
curl http://localhost:8081/order/config | python3 -m json.tool --no-ensure-ascii

# 方式二：@ConfigurationProperties 注入的配置
curl http://localhost:8081/order/config/properties | python3 -m json.tool --no-ensure-ascii

# 兩種方式一起看
curl http://localhost:8081/order/config/all | python3 -m json.tool --no-ensure-ascii
```

---

## 🔑 核心概念

### Client 如何找到自己的配置？

```
application.yml 中的設定               Config Server 中的對應檔案
─────────────────────────          ──────────────────────────────
spring.application.name             → 配置檔名稱
  = "order-service"                   order-service.yml

spring.profiles.active              → 環境專用配置
  = "dev"                             order-service-dev.yml

spring.config.import                → Config Server 地址
  = "configserver:http://localhost:8888"
```

### 兩種注入方式比較

| 特性 | `@Value` | `@ConfigurationProperties` |
|------|----------|---------------------------|
| 用法 | `@Value("${order.max-items}")` | 建立專用的 Properties 類別 |
| 適合 | 注入 1~2 個屬性 | 注入一組相關屬性 |
| 類型安全 | ❌ 字串手寫，容易打錯 | ✅ IDE 自動補全 |
| 巢狀物件 | ❌ 不支援 | ✅ 天然支援 |
| 動態刷新 | 需加 `@RefreshScope` | 自動支援 |

### 動態刷新配置（不重啟服務）

1. 修改 Config Server 中的配置檔
2. 呼叫 Client 的 refresh 端點：

```bash
curl -X POST http://localhost:8081/actuator/refresh
```

3. 再次查詢，配置已更新！

---

## 🔄 切換 Profile（環境）

修改 `application.yml` 中的 `spring.profiles.active`：

```yaml
spring:
  profiles:
    active: prod    # 改為 prod 就會載入 order-service-prod.yml
```

重啟 Client 即可切換到不同環境的配置。
