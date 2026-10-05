# HƯỚNG DẪN TỰ XÂY DỰNG CACHING PROXY SERVER BẰNG JAVA (OOP & SYSTEM DESIGN)

> Dự án dựa trên yêu cầu từ [roadmap.sh/projects/caching-server](https://roadmap.sh/projects/caching-server).  
> Tài liệu này được thiết kế để bạn có thể tự tay hiện thực (hands-on) từng bước, nắm chắc kiến trúc hướng đối tượng (OOP), các mẫu thiết kế (Design Patterns), và tư duy thiết kế hệ thống có khả năng mở rộng (Extensible System Architecture).

---

## MỤC LỤC
1. [Tổng quan & Yêu cầu đề bài](#1-tổng-quan--yêu-cầu-đề-bài)
2. [Kiến trúc hệ thống & Thiết kế OOP](#2-kiến-trúc-hệ-thống--thiết-kế-oop)
3. [Cấu trúc thư mục chuẩn (Clean Architecture)](#3-cấu-trúc-thư-mục-chuẩn-clean-architecture)
4. [Các Mẫu Thiết Kế (Design Patterns) áp dụng](#4-các-mẫu-thiết-kế-design-patterns-áp-dụng)
5. [Lộ trình từng bước tự Code (Step-by-Step Implementation)](#5-lộ-trình-từng-bước-tự-code-step-by-step-implementation)
   - [Phase 1: Domain Models](#phase-1-domain-models)
   - [Phase 2: Cache Engine & Thuật toán Eviction (LRU / FIFO / LFU)](#phase-2-cache-engine--thuật-toán-eviction-lru--fifo--lfu)
   - [Phase 3: Storage Layer (In-Memory & Persistent File Storage)](#phase-3-storage-layer-in-memory--persistent-file-storage)
   - [Phase 4: Origin Client (Forwarding Request sang Server gốc)](#phase-4-origin-client-forwarding-request-sang-server-gốc)
   - [Phase 5: HTTP Proxy Server & Pipeline xử lý Cache Header](#phase-5-http-proxy-server--pipeline-xử-lý-cache-header)
   - [Phase 6: CLI Engine (Command Pattern & Argument Parsing)](#phase-6-cli-engine-command-pattern--argument-parsing)
6. [Cơ chế Clear Cache giữa các Process](#6-cơ-chế-clear-cache-giữa-các-process)
7. [Hướng dẫn biên dịch & chạy thử nghiệm (Verification)](#7-hướng-dẫn-biên-dịch--chạy-thử-nghiệm-verification)
8. [Tiêu chí tự đánh giá & Mở rộng nâng cao](#8-tiêu-chí-tự-đánh-giá--mở-rộng-nâng-cao)

---

## 1. TỔNG QUAN & YÊU CẦU ĐỀ BÀI

### Mục tiêu:
Xây dựng một công cụ dòng lệnh (CLI) khởi động một **Caching Proxy Server**. Server này đóng vai trò trung gian:
1. Lắng nghe HTTP request từ client (ví dụ: browser, curl, Postman).
2. Kiểm tra xem request này đã có trong Cache chưa:
   - **Cache HIT**: Trả về dữ liệu từ Cache ngay lập tức, kèm header `X-Cache: HIT`.
   - **Cache MISS**: Chuyển tiếp (forward) request đến server gốc (**origin**), nhận response, lưu vào Cache, rồi trả về cho client kèm header `X-Cache: MISS`.
3. Cho phép xóa toàn bộ Cache thông qua cờ lệnh `--clear-cache`.

### Cú pháp dòng lệnh yêu cầu:
```bash
# Khởi động proxy server
caching-proxy --port <number> --origin <url>

# Ví dụ thực tế:
caching-proxy --port 3000 --origin http://dummyjson.com

# Lệnh xóa cache:
caching-proxy --clear-cache
```

---

## 2. KIẾN TRÚC HỆ THỐNG & THIẾT KẾ OOP

### Luồng xử lý dữ liệu (Request Lifecycle):
```
Client (curl/browser)
       |
       v (HTTP Request: GET /products)
+-------------------------------------------------------+
|                 Caching Proxy Server                  |
|                                                       |
|  1. Parse Request & tạo Cache Key (VD: "GET:/products")|
|                                                       |
|  2. Kiểm tra CacheService                             |
|       /              \                                |
|  [Có trong Cache]    [Chưa có trong Cache]            |
|       |                       |                       |
|   Cache HIT               Cache MISS                  |
|       |                       |                       |
|   Gắn header:             Forward sang Origin Client  |
|   X-Cache: HIT                | (http://dummyjson.com)|
|       |                   Nhận Response từ Origin     |
|       |                       |                       |
|       |                   Lưu vào CacheService        |
|       |                       |                       |
|       |                   Gắn header:                 |
|       |                   X-Cache: MISS               |
|       \                      /                        |
|        v                    v                         |
|           Trả Response về Client                      |
+-------------------------------------------------------+
```

---

## 3. CẤU TRÚC THƯ MỤC CHUẨN (CLEAN ARCHITECTURE)

Dự án sử dụng Java SE chuẩn (Java 21/27+), không cần cài thêm thư viện ngoài (zero external dependencies) nhờ bộ thư viện tích hợp cực mạnh: `com.sun.net.httpserver.HttpServer`, `java.net.http.HttpClient`, `java.util.concurrent`.

```
Caching-CLI/
│
├── .vscode/
│   └── settings.json                  # Cấu hình sourcePaths: ["src/main/java"]
├── .gitignore
├── README.md
├── GUIDE.md                           # File tài liệu hướng dẫn này
│
└── src/main/java/com/cachingproxy/
    ├── Main.java                      # Điểm vào chính của ứng dụng CLI
    │
    ├── model/                         # Các đối tượng nghiệp vụ (Entities / DTOs)
    │   ├── CachedResponse.java        # Đại diện cho response được cache (status, headers, body, timestamp)
    │   └── ProxyConfig.java           # Cấu hình khởi động (port, origin, cacheStrategy, capacity)
    │
    ├── cache/                         # Động cơ Caching độc lập
    │   ├── Cache.java                 # Interface định nghĩa thao tác Cache<K, V>
    │   ├── EvictionPolicy.java        # Interface chiến lược dọn dẹp cache (LRU, FIFO, LFU)
    │   ├── LruEvictionPolicy.java     # Cài đặt thuật toán LRU (Doubly-Linked List)
    │   ├── FifoEvictionPolicy.java    # Cài đặt FIFO (tùy chọn)
    │   └── storage/
    │       ├── CacheStorage.java      # Interface lưu trữ (In-memory, File, ...)
    │       ├── MemoryCacheStorage.java# Lưu trữ trên RAM (ConcurrentHashMap)
    │       └── FileCacheStorage.java  # Lưu trữ trên đĩa (.cache/) để hỗ trợ --clear-cache đa tiến trình
    │
    ├── proxy/                         # Logic Proxy & Giao tiếp Server gốc
    │   ├── OriginClient.java          # Wrapper gọi HTTP request tới Origin Server
    │   └── ProxyEngine.java           # Điều phối luồng Cache Check -> Forward -> Store
    │
    ├── server/                        # HTTP Server nội bộ
    │   ├── ProxyServer.java           # Khởi tạo và quản lý lifecycle của HttpServer
    │   └── ProxyHttpHandler.java      # Handler tiếp nhận kết nối Socket/HTTP và gửi cho ProxyEngine
    │
    └── cli/                           # Xử lý tham số dòng lệnh (Command Pattern)
        ├── Command.java               # Interface đại diện cho 1 hành động CLI
        ├── StartServerCommand.java    # Thực thi khởi động server
        ├── ClearCacheCommand.java     # Thực thi xóa cache
        └── CliParser.java             # Phân tích args[] thành Command tương ứng
```

---

## 4. CÁC MẪU THIẾT KẾ (DESIGN PATTERNS) ÁP DỤNG

1. **Strategy Pattern (`EvictionPolicy`)**:
   - Tách biệt thuật toán chọn phần tử bị loại bỏ (LRU, FIFO, LFU) khỏi cấu trúc lưu trữ cache.
   - Giúp bạn có thể đổi thuật toán chỉ bằng cách cấu hình mà không cần sửa đổi `CacheService`.

2. **Command Pattern (`Command`)**:
   - Đại diện cho các tác vụ CLI (`StartServerCommand`, `ClearCacheCommand`, `HelpCommand`).
   - Giúp tách rời việc đọc tham số (`CliParser`) và việc thực thi logic lệnh. Dễ dàng thêm tham số mới (ví dụ: `--ttl`, `--max-size`, `--stats`).

3. **Proxy Pattern (`ProxyEngine`)**:
   - Đóng vai trò là vật thay thế/đại diện cho Origin Server, chặn các yêu cầu và điều hướng thông minh.

4. **Repository / Storage Abstraction (`CacheStorage`)**:
   - Tách biệt nơi lưu trữ (RAM hay File/Disk) khỏi logic nghiệp vụ Caching.

5. **Thread-Safety & Concurrency Design**:
   - Sử dụng `ReentrantReadWriteLock` hoặc `ConcurrentHashMap` để bảo đảm an toàn đa luồng khi nhiều request truy cập cùng lúc.
   - Sử dụng `Virtual Threads` (`Executors.newVirtualThreadPerTaskExecutor()`) có sẵn từ Java 21+ để xử lý hàng ngàn request đồng thời với chi phí tài nguyên cực thấp.

---

## 5. LỘ TRÌNH TỪNG BƯỚC TỰ CODE (STEP-BY-STEP IMPLEMENTATION)

---

### Phase 1: Domain Models

Tạo các class mô tả dữ liệu trong package `com.cachingproxy.model`:

#### 1. `CachedResponse.java`
Class này lưu trữ thông tin phản hồi của server để cất vào cache.
- **Thuộc tính cần có**:
  - `int statusCode`: Mã trạng thái HTTP (200, 404, 500,...)
  - `Map<String, List<String>> headers`: Danh sách header trả về từ origin (Content-Type,...)
  - `byte[] body`: Nội dung response dạng byte để lưu được cả văn bản lẫn file nhị phân (JSON, hình ảnh,...).
  - `long timestamp`: Thời điểm lưu cache (tiện cho việc làm TTL - Time To Live sau này).
- **Gợi ý**: Nên thiết kế dạng `immutable` (chỉ có getter, không có setter), có thể dùng `record` trong Java hiện đại hoặc class thông thường.

#### 2. `ProxyConfig.java`
Chứa các tham số cấu hình:
- `int port` (mặc định: 3000)
- `String originUrl` (ví dụ: "http://dummyjson.com")
- `int maxCacheEntries` (ví dụ: 100)
- `String cacheDirectory` (đường dẫn lưu cache trên ổ đĩa, ví dụ: `./.cache`)

---

### Phase 2: Cache Engine & Thuật toán Eviction (LRU / FIFO / LFU)

Nằm trong package `com.cachingproxy.cache`:

#### 1. `Cache.java` (Interface)
```java
package com.cachingproxy.cache;

import java.util.Optional;

public interface Cache<K, V> {
    Optional<V> get(K key);
    void put(K key, V value);
    void remove(K key);
    void clear();
    int size();
}
```

#### 2. `EvictionPolicy.java` (Interface)
```java
package com.cachingproxy.cache;

public interface EvictionPolicy<K> {
    void keyAccessed(K key);   // Gọi khi có thao tác get hoặc update
    void keyAdded(K key);      // Gọi khi thêm mới key
    K evictKey();              // Trả về key cần bị loại bỏ khi cache đầy
    void keyRemoved(K key);    // Gọi khi key bị xóa chủ động
    void clear();
}
```

#### 3. Cài đặt thuật toán LRU (`LruEvictionPolicy.java`)
- **Nguyên lý LRU**: Phần tử ít được sử dụng gần đây nhất sẽ bị xóa trước khi đạt ngưỡng dung lượng tối đa.
- **Cấu trúc dữ liệu**:
  - Kết hợp một **Doubly-Linked List (Danh sách liên kết đôi)** với một **HashMap<K, Node>**:
    - Khi 1 key được truy cập (`keyAccessed`): Di chuyển Node tương ứng lên đầu (Head) danh sách.
    - Khi cần loại bỏ (`evictKey`): Lấy Node ở cuối (Tail) danh sách, xóa khỏi map và list.
    - Thời gian thao tác: $O(1)$ cho cả đọc, ghi và di chuyển!

---

### Phase 3: Storage Layer (In-Memory & Persistent File Storage)

Nằm trong package `com.cachingproxy.cache.storage`:

#### 1. `CacheStorage.java`
Định nghĩa việc lưu/đọc dữ liệu vật lý:
```java
package com.cachingproxy.cache.storage;

import java.util.Optional;

public interface CacheStorage<K, V> {
    Optional<V> read(K key);
    void write(K key, V value);
    void delete(K key);
    void clearAll();
}
```

#### 2. `MemoryCacheStorage.java`
- Sử dụng `ConcurrentHashMap<K, V>` để lưu trên RAM.
- Truy xuất cực nhanh, phù hợp cho single-session proxy.

#### 3. `FileCacheStorage.java` (Hỗ trợ giải quyết `--clear-cache`)
- Lưu các cached response vào thư mục `.cache/` dưới dạng file.
- Key được băm (ví dụ SHA-256 hoặc encode an toàn) để làm tên file.
- Khi user gõ `caching-proxy --clear-cache` ở terminal khác, class này chỉ việc xóa toàn bộ file trong thư mục `.cache/`!

---

### Phase 4: Origin Client (Forwarding Request sang Server gốc)

Nằm trong package `com.cachingproxy.proxy`:

#### `OriginClient.java`
Sử dụng thư viện `java.net.http.HttpClient` (Java SE chuẩn):
```java
package com.cachingproxy.proxy;

import com.cachingproxy.model.CachedResponse;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class OriginClient {
    private final String originBaseUrl;
    private final HttpClient httpClient;

    public OriginClient(String originBaseUrl) {
        // Chuẩn hóa URL (bỏ dấu gạch chéo cuối nếu có)
        this.originBaseUrl = originBaseUrl.endsWith("/") 
            ? originBaseUrl.substring(0, originBaseUrl.length() - 1) 
            : originBaseUrl;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    }

    public CachedResponse forward(String method, String pathAndQuery, byte[] requestBody, java.util.Map<String, java.util.List<String>> headers) throws Exception {
        String targetUrl = originBaseUrl + pathAndQuery;
        // Xây dựng HttpRequest (lọc bỏ các hop-by-hop header như Host, Content-Length)
        // Gửi qua httpClient.send(...)
        // Đóng gói HttpResponse nhận được thành CachedResponse và trả về.
    }
}
```

> **Lưu ý quan trọng về Header**:
> Khi forward request và response, một số header HTTP chuẩn thuộc loại "Restricted / Hop-by-hop" (như `Host`, `Connection`, `Transfer-Encoding`, `Content-Length`) cần được lọc bỏ hoặc để `HttpClient` tự quản lý, tránh gặp lỗi `IllegalArgumentException: restricted header name`.

---

### Phase 5: HTTP Proxy Server & Pipeline xử lý Cache Header

Nằm trong package `com.cachingproxy.server`:

#### 1. `ProxyHttpHandler.java`
Triển khai `com.sun.net.httpserver.HttpHandler`:
1. Lấy thông tin request từ `HttpExchange`:
   - HTTP Method: `exchange.getRequestMethod()` (GET, POST,...)
   - Request Path & Query: `exchange.getRequestURI().toString()`
2. Tạo Cache Key:
   ```java
   String cacheKey = exchange.getRequestMethod() + ":" + exchange.getRequestURI().toString();
   ```
3. Kiểm tra Cache:
   - Nếu tìm thấy trong cache:
     - Gắn header `X-Cache: HIT`
     - Sao chép các headers từ `CachedResponse` vào `exchange.getResponseHeaders()`
     - Gửi response status và body:
       ```java
       exchange.sendResponseHeaders(cachedResponse.statusCode(), cachedResponse.body().length);
       exchange.getResponseBody().write(cachedResponse.body());
       ```
   - Nếu không tìm thấy trong cache (Cache MISS):
     - Gọi `originClient.forward(...)` để lấy dữ liệu từ server gốc.
     - Lưu kết quả mới vào Cache.
     - Gắn header `X-Cache: MISS`.
     - Trả dữ liệu về cho client.

#### 2. `ProxyServer.java`
Quản lý vòng đời Server:
```java
HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
// Sử dụng Virtual Threads của Java để tối ưu hiệu năng
server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
server.createContext("/", new ProxyHttpHandler(proxyEngine));
server.start();
```

---

### Phase 6: CLI Engine (Command Pattern & Argument Parsing)

Nằm trong package `com.cachingproxy.cli`:

#### 1. `Command.java`
```java
package com.cachingproxy.cli;

public interface Command {
    void execute() throws Exception;
}
```

#### 2. `StartServerCommand.java`
- Nhận `int port` và `String originUrl`.
- Khởi tạo `CacheStorage`, `EvictionPolicy`, `ProxyEngine`, `OriginClient` và `ProxyServer`.
- Gọi `server.start()` và in thông báo sẵn sàng ra terminal:
  ```
  Caching Proxy Server started on port 3000
  Forwarding requests to: http://dummyjson.com
  Press Ctrl+C to stop.
  ```

#### 3. `ClearCacheCommand.java`
- Khởi tạo cơ chế xóa cache (xóa thư mục `.cache/`).
- In thông báo:
  ```
  Cache cleared successfully.
  ```

#### 4. `CliParser.java`
- Nhận mảng `String[] args`.
- Duyệt qua các flag:
  - Nếu có `--clear-cache`: trả về `new ClearCacheCommand()`
  - Nếu có `--port <num>` và `--origin <url>`: parse tham số và trả về `new StartServerCommand(port, origin)`
  - Nếu thiếu tham số hoặc gõ sai: in cú pháp hướng dẫn sử dụng (Help).

#### 5. `Main.java` (Điểm bắt đầu)
```java
package com.cachingproxy;

import com.cachingproxy.cli.CliParser;
import com.cachingproxy.cli.Command;

public class Main {
    public static void main(String[] args) {
        try {
            CliParser parser = new CliParser();
            Command command = parser.parse(args);
            command.execute();
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            printUsage();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  caching-proxy --port <number> --origin <url>");
        System.out.println("  caching-proxy --clear-cache");
    }
}
```

---

## 6. CƠ CHẾ CLEAR CACHE GIỮA CÁC PROCESS

Một câu hỏi quan trọng trong thiết kế hệ thống:  
> *Khi server đang chạy ở Terminal 1, làm sao lệnh `caching-proxy --clear-cache` chạy ở Terminal 2 có thể xóa được cache?*

Có 2 giải pháp kiến trúc phổ biến và chuẩn mực:

### Giải pháp A: Shared Disk / Persistent File Cache (Khuyên dùng - Đơn giản & Hiệu quả)
- Mọi dữ liệu cache được lưu trữ/đồng bộ tại thư mục chung: `./.cache/` (hoặc cấu hình được).
- Khi Terminal 2 gọi `caching-proxy --clear-cache`, lệnh này đơn giản là xóa sạch các file trong thư mục `./.cache/`.
- Khi Terminal 1 tiếp tục nhận request, nó đọc lại từ đĩa hoặc kiểm tra thấy file đã mất -> tự động hiểu là Cache MISS và fetch lại từ Origin!

### Giải pháp B: Admin Endpoint qua HTTP / Socket IPC
- Server mở một endpoint nội bộ (ví dụ: `POST http://localhost:<port>/__admin/clear-cache` hoặc một UNIX/TCP socket).
- Lệnh `--clear-cache` gửi tín hiệu HTTP POST hoặc Socket đến server đang chạy để bảo nó xóa bộ nhớ trong RAM.

> **Khuyến nghị**: Hãy bắt đầu với **Giải pháp A (File Storage)** hoặc **Tiered Storage (L1 RAM + L2 Disk)** vì nó giải quyết hoàn hảo bài toán đa tiến trình mà không làm phức tạp hóa mạng.

---

## 7. HƯỚNG DẪN BIÊN DỊCH & CHẠY THỬ NGHIỆM (VERIFICATION)

### 1. Biên dịch dự án bằng `javac`
Mở PowerShell tại thư mục gốc `d:\code\java\Caching-CLI`:
```powershell
# Tạo thư mục chứa file class nếu chưa có
if (-not (Test-Path "bin")) { New-Item -ItemType Directory -Path "bin" }

# Biên dịch toàn bộ mã nguồn Java vào thư mục bin
& "D:\game\javajdk\bin\javac.exe" -d bin (Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
```

### 2. Khởi động Caching Proxy
```powershell
& "D:\game\javajdk\bin\java.exe" -cp bin com.cachingproxy.Main --port 3000 --origin http://dummyjson.com
```

### 3. Kiểm thử với `curl` (ở một cửa sổ Terminal khác)

**Lần gọi 1 (Mong đợi Cache MISS):**
```bash
curl -i http://localhost:3000/products
```
Kết quả mong đợi trong header:
```http
HTTP/1.1 200 OK
...
X-Cache: MISS
```

**Lần gọi 2 (Mong đợi Cache HIT):**
```bash
curl -i http://localhost:3000/products
```
Kết quả mong đợi trong header:
```http
HTTP/1.1 200 OK
...
X-Cache: HIT
```

**Kiểm tra xóa cache:**
```powershell
& "D:\game\javajdk\bin\java.exe" -cp bin com.cachingproxy.Main --clear-cache
```

**Lần gọi 3 sau khi xóa cache:**
```bash
curl -i http://localhost:3000/products
```
Kết quả mong đợi:
```http
X-Cache: MISS
```

---

## 8. TIÊU CHÍ TỰ ĐÁNH GIÁ & MỞ RỘNG NÂNG CAO

Sau khi hoàn thành, bạn có thể tự kiểm tra code của mình theo các tiêu chí sau:

1. **Tính độc lập (Loose Coupling)**:
   - Các class trong package `cache` có thể được mang sang 1 project khác sử dụng mà không phụ thuộc vào `com.sun.net.httpserver` hay `OriginClient`.
2. **Nguyên lý Single Responsibility (SRP)**:
   - Mỗi class chỉ làm 1 việc duy nhất (Handler chỉ nhận request, Client chỉ forward, Cache chỉ quản lý lưu trữ/thuật toán).
3. **Mở rộng (Open-Closed Principle)**:
   - Khi muốn thêm thuật toán dọn dẹp mới (ví dụ LFU - Least Frequently Used), bạn chỉ cần viết class mới `LfuEvictionPolicy implements EvictionPolicy` mà không phải sửa 1 dòng code nào trong `ProxyEngine`.
4. **Mở rộng nâng cao (Bonus Features)**:
   - Thêm tham số `--ttl <seconds>`: Tự động hết hạn cache sau $N$ giây.
   - Hỗ trợ các phương thức khác (POST/PUT/DELETE) -> vô hiệu hóa cache (cache invalidation) cho các resource tương ứng.
   - Tạo file script `caching-proxy.bat` hoặc alias trên Windows để gõ trực tiếp `caching-proxy --port 3000 --origin http://dummyjson.com`.
