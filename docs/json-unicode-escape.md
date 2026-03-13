# JSON 中文顯示為 `\uXXXX` Unicode 跳脫序列問題

## 問題描述

呼叫 API 後，回傳的中文變成 `\uXXXX` 格式：

```json
{
    "\u8aaa\u660e": "\u4ee5\u4e0b\u662f\u7528 @Value \u65b9\u5f0f..."
}
```

這 **不是 bug**，`\uXXXX` 是 JSON 規範中合法的表示方式，不影響功能。

---

## 知識點一：Jackson 預設會跳脫非 ASCII 字元

Spring Boot 使用的 JSON 序列化器 **Jackson**，對非 ASCII 字元（如中文）預設會轉為 `\uXXXX` 格式。

### 解決方式

在 Spring Boot 中新增 Jackson 配置，禁用非 ASCII 跳脫：

```java
import com.fasterxml.jackson.core.json.JsonWriteFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilderCustomizer;

@Configuration
public class JacksonConfig {
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> builder.featuresToDisable(
            JsonWriteFeature.ESCAPE_NON_ASCII
        );
    }
}
```

> [!NOTE]
> Jackson 預設行為其實不一定會跳脫非 ASCII，這取決於版本和使用方式。
> 若 Map 的 key 或 value 包含中文，某些情境下才會觸發跳脫。

---

## 知識點二：`python3 -m json.tool` 預設不還原 Unicode 跳脫

即使 API 回傳的 JSON 裡中文已經是原始字元，`python3 -m json.tool` 在格式化輸出時，**預設會把非 ASCII 字元轉為 `\uXXXX`**。

### 解決方式

加上 `--no-ensure-ascii` 參數：

```bash
curl http://localhost:8081/order/config | python3 -m json.tool --no-ensure-ascii
```

### 替代工具：使用 `jq`

`jq` 預設就會正確顯示中文，推薦使用：

```bash
curl -s http://localhost:8081/order/config | jq .
```
