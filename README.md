# Caching Proxy Server CLI

A lightweight, modular CLI caching proxy server built in Java, based on the [roadmap.sh Caching Server Project](https://roadmap.sh/projects/caching-server).

The caching proxy forwards HTTP client requests to an origin server, caches the responses in memory (LRU eviction), and serves subsequent identical requests directly from cache.

---

## Features

- **CLI Interface**: Start the proxy server or clear the cache using clean CLI arguments.
- **Cache Hit / Miss Identification**:
  - `X-Cache: MISS` – Fetched from the origin server; only GET responses with status 200 are cached.
  - `X-Cache: HIT` – Returned directly from cache without contacting the origin server.
- **Cache Eviction**: Automatic LRU (Least Recently Used) cache eviction when capacity is reached.
- **Cache TTL**: Entries expire 60 seconds after being stored. Cache hits do not extend the TTL. Expired entries are removed on access, insertion, or size checks.
- **Clean & Balanced OOP Architecture**:
  - Divided cleanly into CLI, Server, Cache, and Model modules across 6 focused classes.
  - High concurrency support via Java Virtual Threads.

---

## Project Structure

```
Caching-CLI/
├── .vscode/                               # VS Code Java configuration
├── src/main/java/com/cachingproxy/
│   ├── Main.java                          # CLI application entry point
│   ├── cli/
│   │   └── CliParser.java                 # Parses --port, --origin, --clear-cache
│   ├── model/
│   │   └── CachedResponse.java            # Immutable response model (status, headers, body)
│   ├── cache/
│   │   └── CacheManager.java              # Thread-safe in-memory LRU cache manager
│   └── server/
│       ├── OriginForwarder.java           # HTTP client forwarding requests to origin server
│       └── ProxyServer.java               # Embedded HttpServer coordinating HIT/MISS flow
└── README.md
```

---

## Prerequisites

- **Java Development Kit (JDK) 21+** (Java 27 supported)
- Zero external dependencies (uses standard Java SE library).

---

## How to Build & Run

### 1. Compile

```powershell
# Create output directory
if (-not (Test-Path "bin")) { New-Item -ItemType Directory -Path "bin" }

# Compile source files
javac -d bin (Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
```

### 2. Start Proxy Server

```powershell
java -cp bin com.cachingproxy.Main --port 3000 --origin http://dummyjson.com
```

### 3. Clear Cache

```powershell
java -cp bin com.cachingproxy.Main --clear-cache
```

The command reports success only when the running server returns HTTP 200. Connection failures and non-200 responses produce an error and exit code 1.

---

## Testing with `curl`

### First Request (Cache MISS)
```bash
curl.exe -i "http://localhost:3000/products?limit=1"
```
Expected header:
```http
X-Cache: MISS
```

### Second Request (Cache HIT)
```bash
curl.exe -i "http://localhost:3000/products?limit=1"
```
Expected header:
```http
X-Cache: HIT
```
