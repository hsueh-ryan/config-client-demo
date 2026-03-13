package com.ryan.configclientdemo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 訂單服務配置屬性類別
 *
 * === @ConfigurationProperties 說明 ===
 *
 * 這個註解會自動將配置檔中以 "order" 為前綴的屬性，
 * 綁定到這個類別的對應欄位上。
 *
 * 例如，Config Server 回傳的配置中：
 *   order.max-items: 100
 *   order.default-currency: TWD
 *   order.notification.enabled: true
 *   order.notification.email: admin@example.com
 *
 * 會自動綁定到：
 *   this.maxItems = 100
 *   this.defaultCurrency = "TWD"
 *   this.notification.enabled = true
 *   this.notification.email = "admin@example.com"
 *
 * === 與 @Value 的比較 ===
 *
 * @Value("${order.max-items}")  → 適合注入「單一」屬性值
 * @ConfigurationProperties      → 適合注入「一組」相關屬性（推薦）
 *
 * @ConfigurationProperties 的優點：
 * 1. 類型安全（有 IDE 自動補全）
 * 2. 可以驗證（搭配 @Validated）
 * 3. 結構清晰，方便管理
 */
@Component
@ConfigurationProperties(prefix = "order")
public class OrderProperties {

    /**
     * 最大訂單項目數量
     * 對應配置：order.max-items
     * default profile: 50, dev profile: 100, prod profile: 200
     */
    private int maxItems;

    /**
     * 預設幣別
     * 對應配置：order.default-currency
     */
    private String defaultCurrency;

    /**
     * 通知設定（巢狀物件）
     * 對應配置：order.notification.*
     */
    private Notification notification = new Notification();

    // ============================================================
    // Getter / Setter
    // Spring Boot 需要透過 setter 來注入屬性值
    // ============================================================

    public int getMaxItems() {
        return maxItems;
    }

    public void setMaxItems(int maxItems) {
        this.maxItems = maxItems;
    }

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = defaultCurrency;
    }

    public Notification getNotification() {
        return notification;
    }

    public void setNotification(Notification notification) {
        this.notification = notification;
    }

    /**
     * 巢狀類別：通知設定
     *
     * 對應 YAML 結構：
     * order:
     *   notification:
     *     enabled: true
     *     email: admin@example.com
     */
    public static class Notification {

        /** 是否啟用通知 */
        private boolean enabled;

        /** 通知信箱 */
        private String email;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}
