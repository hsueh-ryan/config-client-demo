package com.ryan.configclientdemo.controller;

import com.ryan.configclientdemo.config.OrderProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 訂單配置展示 Controller
 *
 * 這個 Controller 提供 API 讓你檢視從 Config Server 拉取到的配置值。
 *
 * === @RefreshScope 說明 ===
 *
 * 加上 @RefreshScope 後，當你呼叫 POST /actuator/refresh 時，
 * Spring 會重新建立這個 Bean，讓 @Value 注入的值更新為最新配置。
 *
 * 不加 @RefreshScope 的話，即使呼叫了 /actuator/refresh，
 * 用 @Value 注入的值也不會改變（因為 Bean 是 Singleton，只建立一次）。
 *
 * 注意：@ConfigurationProperties 的類別不需要 @RefreshScope，
 * 它會自動刷新！
 *
 * === 兩種注入方式的比較 ===
 *
 * 方式一：@Value（簡單直接，適合少量屬性）
 *   @Value("${order.max-items}")
 *   private int maxItems;
 *
 * 方式二：@ConfigurationProperties（類型安全，適合大量屬性）
 *   @Autowired
 *   private OrderProperties orderProperties;
 *
 * 本 Controller 同時示範兩種方式，方便學習比較。
 */
@RestController
@RefreshScope
@RequestMapping("/order")
public class OrderConfigController {

    // ============================================================
    // 方式一：使用 @Value 注入單一屬性
    // ============================================================

    /**
     * 從 Config Server 讀取的 order.max-items 值
     * @Value 中可以指定預設值，格式：${key:defaultValue}
     */
    @Value("${order.max-items:10}")
    private int maxItems;

    @Value("${order.default-currency:USD}")
    private String defaultCurrency;

    /**
     * 從 Config Server 讀取共用配置中的 app.description
     * 這個值來自 config-repo/application.yml（所有服務共用）
     */
    @Value("${app.description:N/A}")
    private String appDescription;

    @Value("${app.version:0.0.0}")
    private String appVersion;

    // ============================================================
    // 方式二：使用 @ConfigurationProperties 注入整組屬性
    // ============================================================

    private final OrderProperties orderProperties;

    /**
     * 透過建構子注入 OrderProperties
     * （推薦使用建構子注入，而非 @Autowired 欄位注入）
     */
    public OrderConfigController(OrderProperties orderProperties) {
        this.orderProperties = orderProperties;
    }

    // ============================================================
    // API 端點
    // ============================================================

    /**
     * GET /order/config
     * 展示用 @Value 方式讀取到的配置值
     *
     * 測試方式：
     *   curl http://localhost:8081/order/config
     */
    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("說明", "以下是用 @Value 方式從 Config Server 讀取的配置");
        config.put("order.max-items", maxItems);
        config.put("order.default-currency", defaultCurrency);
        config.put("app.description（共用配置）", appDescription);
        config.put("app.version（共用配置）", appVersion);
        return config;
    }

    /**
     * GET /order/config/properties
     * 展示用 @ConfigurationProperties 方式讀取到的配置值
     *
     * 測試方式：
     *   curl http://localhost:8081/order/config/properties
     */
    @GetMapping("/config/properties")
    public Map<String, Object> getConfigProperties() {
        Map<String, Object> config = new LinkedHashMap<>();
        config.put("說明", "以下是用 @ConfigurationProperties 方式從 Config Server 讀取的配置");
        config.put("order.maxItems", orderProperties.getMaxItems());
        config.put("order.defaultCurrency", orderProperties.getDefaultCurrency());
        config.put("order.notification.enabled", orderProperties.getNotification().isEnabled());
        config.put("order.notification.email", orderProperties.getNotification().getEmail());
        return config;
    }

    /**
     * GET /order/config/all
     * 同時展示兩種方式，方便比較
     *
     * 測試方式：
     *   curl http://localhost:8081/order/config/all
     */
    @GetMapping("/config/all")
    public Map<String, Object> getAllConfig() {
        Map<String, Object> config = new LinkedHashMap<>();

        // @Value 方式
        Map<String, Object> valueWay = new LinkedHashMap<>();
        valueWay.put("order.max-items", maxItems);
        valueWay.put("order.default-currency", defaultCurrency);
        config.put("方式一：@Value", valueWay);

        // @ConfigurationProperties 方式
        Map<String, Object> propsWay = new LinkedHashMap<>();
        propsWay.put("order.maxItems", orderProperties.getMaxItems());
        propsWay.put("order.defaultCurrency", orderProperties.getDefaultCurrency());
        propsWay.put("order.notification.enabled", orderProperties.getNotification().isEnabled());
        propsWay.put("order.notification.email", orderProperties.getNotification().getEmail());
        config.put("方式二：@ConfigurationProperties", propsWay);

        // 共用配置
        Map<String, Object> shared = new LinkedHashMap<>();
        shared.put("app.description", appDescription);
        shared.put("app.version", appVersion);
        config.put("共用配置（application.yml）", shared);

        return config;
    }
}
