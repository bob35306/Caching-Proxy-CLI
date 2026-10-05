# Caching Proxy Server CLI (Java)

Một công cụ dòng lệnh (CLI) xây dựng Caching Proxy Server bằng ngôn ngữ Java theo chuẩn từ [roadmap.sh/projects/caching-server](https://roadmap.sh/projects/caching-server).

Dự án được thiết kế chuẩn mực theo tư duy **Hướng đối tượng (OOP)**, **Mẫu thiết kế (Design Patterns)** và kiến trúc phân lớp sạch (**Clean Architecture**), dễ bảo trì và có khả năng mở rộng cao.

---

## 📌 Hướng dẫn tự thực hiện chi tiết

Tài liệu hướng dẫn toàn diện từ kiến trúc, sơ đồ lớp, thuật toán cache, luồng xử lý request, tới cách biên dịch và kiểm thử đã được chuẩn bị đầy đủ tại:

👉 **[Đọc tài liệu hướng dẫn chi tiết tại GUIDE.md](file:///d:/code/java/Caching-CLI/GUIDE.md)**

---

## 🎯 Yêu cầu & Tính năng chính

- [x] Khởi động Proxy Server qua CLI: `caching-proxy --port <port> --origin <url>`
- [x] Chuyển tiếp request đến Origin Server và cache phản hồi.
- [x] Đánh dấu trạng thái cache qua response header:
  - `X-Cache: HIT` nếu phản hồi được lấy từ Cache.
  - `X-Cache: MISS` nếu phản hồi được lấy từ Origin Server và lưu mới vào Cache.
- [x] Lệnh xóa sạch cache qua CLI: `caching-proxy --clear-cache`
- [x] Kiến trúc mở rộng (Extensible):
  - Hỗ trợ đổi thuật toán Eviction (LRU / FIFO / LFU qua Strategy Pattern).
  - Hỗ trợ đa dạng bộ nhớ lưu trữ (In-memory, File-based Persistent Storage qua Repository Pattern).
  - Tận dụng tính năng Virtual Threads của Java hiện đại để xử lý concurrent requests mượt mà.

---

## 📂 Cấu trúc thư mục

```
Caching-CLI/
├── .vscode/               # Cấu hình môi trường VS Code Java
├── src/main/java/com/cachingproxy/
│   ├── Main.java          # Entry point
│   ├── model/             # CachedResponse, ProxyConfig
│   ├── cache/             # Cache interface, EvictionPolicy (LRU, FIFO), Storage
│   ├── proxy/             # OriginClient, ProxyEngine
│   ├── server/            # HttpServer, HttpHandler
│   └── cli/               # Command Pattern, CliParser
├── bin/                   # Thư mục chứa bytecode sau khi biên dịch
├── GUIDE.md               # Tài liệu chi tiết hướng dẫn tự làm
└── README.md              # Giới thiệu dự án
```

---

## 🚀 Lệnh chạy mẫu (Windows PowerShell)

```powershell
# 1. Biên dịch
& "D:\game\javajdk\bin\javac.exe" -d bin (Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)

# 2. Chạy Server
& "D:\game\javajdk\bin\java.exe" -cp bin com.cachingproxy.Main --port 3000 --origin http://dummyjson.com

# 3. Xóa Cache
& "D:\game\javajdk\bin\java.exe" -cp bin com.cachingproxy.Main --clear-cache
```
