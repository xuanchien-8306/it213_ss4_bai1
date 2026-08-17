# Cơ chế nạp Profile động của Spring Boot

Spring Boot hỗ trợ cơ chế **Profiles** để quản lý cấu hình riêng cho từng môi trường như Local, Test, Staging và Production. Trong bài toán AI Logistics Incident Reporter, hệ thống sử dụng hai profile là `local` và `cloud` để chuyển đổi giữa mô hình AI chạy cục bộ và mô hình AI thông qua OpenRouter.

## 1. Cấu hình Profile mặc định

Trong file `application.properties`, hệ thống khai báo:

```properties
spring.application.name=bai1
spring.profiles.active=local
```

Thuộc tính `spring.profiles.active=local` chỉ ra rằng profile `local` là profile được kích hoạt mặc định khi ứng dụng khởi động.

Khi đó Spring Boot sẽ đọc cấu hình chung trong:

```text
application.properties
```

sau đó nạp thêm cấu hình của profile đang hoạt động:

```text
application-local.properties
```

Nhờ cơ chế này, các thông tin riêng của môi trường Local được tách biệt khỏi cấu hình chung của ứng dụng.

---

## 2. Profile Local

Trong `application-local.properties`, hệ thống cấu hình Spring AI sử dụng Ollama:

```properties
spring.ai.model.chat=ollama
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.model=qwen2.5-coder:7b
```

Khi profile `local` được kích hoạt, Spring Boot tạo môi trường cấu hình tương ứng và Spring AI sử dụng các giá trị trên để kết nối tới Ollama đang chạy tại cổng `11434`.

Luồng xử lý có thể mô tả như sau:

```text
Spring Boot
    ↓
spring.profiles.active=local
    ↓
application-local.properties
    ↓
Spring AI Ollama
    ↓
http://localhost:11434
    ↓
qwen2.5-coder:7b
```

---

## 3. Chuyển sang Profile Cloud

Profile mặc định có thể được ghi đè khi khởi động ứng dụng bằng tham số:

```bash
--spring.profiles.active=cloud
```

Khi đó Spring Boot không sử dụng `local` làm profile hoạt động nữa mà chuyển sang profile `cloud`.

Hệ thống sẽ nạp:

```text
application.properties
+
application-cloud.properties
```

Trong `application-cloud.properties`, Spring AI được cấu hình sử dụng OpenRouter:

```properties
spring.ai.model.chat=openai
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.api-key=${ROUTER_API_KEY}
spring.ai.openai.chat.model=google/gemini-2.5-flash
```

Luồng xử lý lúc này:

```text
Spring Boot
    ↓
--spring.profiles.active=cloud
    ↓
application-cloud.properties
    ↓
Spring AI OpenAI-compatible
    ↓
OpenRouter
    ↓
google/gemini-2.5-flash
```

API Key được đọc từ biến môi trường `ROUTER_API_KEY` thay vì ghi trực tiếp vào mã nguồn, giúp tránh lộ thông tin nhạy cảm khi đưa project lên GitHub.

---

## 4. Cơ chế ghi đè cấu hình

Spring Boot cho phép tham số cấu hình truyền từ command line ghi đè lên các giá trị được khai báo trong file cấu hình.

Ví dụ, mặc định:

```properties
spring.profiles.active=local
```

nên khi chạy:

```bash
gradlew.bat bootRun
```

hệ thống sử dụng:

```text
local
```

Nếu chạy:

```bash
gradlew.bat bootRun --args="--spring.profiles.active=cloud"
```

thì profile được kích hoạt sẽ chuyển thành:

```text
cloud
```

mà không cần thay đổi mã nguồn Java.

Đây chính là cơ chế giúp ứng dụng có thể chuyển đổi môi trường linh hoạt trong quá trình phát triển và triển khai.

---

## 5. Tại sao không cần sửa mã nguồn Java?

Controller và các lớp xử lý nghiệp vụ không cần chứa các câu lệnh kiểu:

```java
if (environment.equals("local")) {
    // sử dụng Ollama
} else {
    // sử dụng OpenRouter
}
```

Thay vào đó, Spring Boot và Spring AI đọc cấu hình từ Environment và tự động khởi tạo các Bean phù hợp với profile đang hoạt động.

Vì vậy, cùng một mã nguồn Java có thể chạy theo hai cấu hình:

```text
Local
Ollama
qwen2.5-coder:7b
```

hoặc:

```text
Cloud
OpenRouter
google/gemini-2.5-flash
```

Chỉ bằng cách thay đổi profile lúc khởi động.

---

## 6. Kết luận

Cơ chế Spring Profiles giúp tách biệt cấu hình giữa các môi trường mà không làm thay đổi logic nghiệp vụ của ứng dụng.

Trong bài tập này:

* `local` sử dụng Ollama và `qwen2.5-coder:7b`.
* `cloud` sử dụng OpenRouter và `google/gemini-2.5-flash`.
* `application.properties` chứa cấu hình chung và profile mặc định.
* `application-local.properties` chứa cấu hình Local.
* `application-cloud.properties` chứa cấu hình Cloud.
* Tham số `--spring.profiles.active` cho phép chuyển đổi profile khi khởi động.

Do đó, hệ thống đạt được yêu cầu **Hybrid AI linh hoạt**, có thể thay đổi môi trường triển khai mà không cần sửa đổi mã nguồn Java.

## Minh chứng chạy thực tế
![img.png](img.png)
![img_1.png](img_1.png)
