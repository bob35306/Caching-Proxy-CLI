# Caching Proxy Server CLI

A lightweight CLI caching proxy server built in Java, based on the [roadmap.sh Caching Server Project](https://roadmap.sh/projects/caching-server).

The caching proxy forwards HTTP client requests to an origin server, caches the origin responses, and serves subsequent identical requests directly from cache.

---

## Features

- **CLI-Driven**: Start the proxy server or clear the cache using straightforward command-line options.
- **Cache Hit / Miss Inspection**:
  - `X-Cache: MISS` – The response was fetched from the origin server and saved to cache.
  - `X-Cache: HIT` – The response was returned directly from cache without contacting the origin server.
- **Cache Invalidation**: Clear all cached data via `--clear-cache`.
- **Extensible OOP Architecture**:
  - Pluggable eviction strategies (LRU, FIFO, LFU) via Strategy Pattern.
  - Modular storage backends (In-memory, persistent disk storage) via Repository Pattern.
  - Multi-threaded request handling utilizing modern Java Virtual Threads.

---

## Project Structure

```
Caching-CLI/
├── .vscode/                               # VS Code Java configuration
├── src/main/java/com/cachingproxy/
│   ├── Main.java                          # CLI application entry point
│   ├── model/
│   │   ├── CachedResponse.java            # Immutable cached HTTP response model
│   │   └── ProxyConfig.java               # Proxy configuration model
│   ├── cache/
│   │   ├── Cache.java                     # Cache interface (get, put, remove, clear)
│   │   ├── CacheService.java              # Cache coordinator with storage & eviction policy
│   │   ├── EvictionPolicy.java            # Eviction strategy interface
│   │   ├── LruEvictionPolicy.java         # Least-Recently-Used eviction algorithm
│   │   └── storage/
│   │       ├── CacheStorage.java          # Storage abstraction
│   │       ├── MemoryCacheStorage.java    # In-memory RAM storage
│   │       └── FileCacheStorage.java      # Disk persistent storage
│   ├── proxy/
│   │   ├── OriginClient.java              # HTTP client forwarding requests to origin
│   │   └── ProxyEngine.java               # Core caching proxy orchestration
│   ├── server/
│   │   ├── ProxyServer.java               # HTTP server lifecycle management
│   │   └── ProxyHttpHandler.java          # Incoming HTTP request handler
│   └── cli/
│       ├── Command.java                   # Command interface (Command pattern)
│       ├── StartServerCommand.java        # Starts the caching proxy server
│       ├── ClearCacheCommand.java         # Clears cached responses
│       └── CliParser.java                 # CLI argument parser
└── README.md
```

---

## Prerequisites

- **Java Development Kit (JDK) 21+** (Java 27 supported)
- No third-party dependencies required (built with Java SE standard library).

---

## How to Build & Run

### 1. Compile

Using PowerShell on Windows:

```powershell
# Create output directory
if (-not (Test-Path "bin")) { New-Item -ItemType Directory -Path "bin" }

# Compile all Java source files
javac -d bin (Get-ChildItem -Path "src/main/java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName)
```

### 2. Start the Proxy Server

```powershell
java -cp bin com.cachingproxy.Main --port 3000 --origin http://dummyjson.com
```

### 3. Clear Cache

```powershell
java -cp bin com.cachingproxy.Main --clear-cache
```

---

## Verification & Testing

Open another terminal and send HTTP requests to test caching:

### First Request (Cache MISS)
```bash
curl -i http://localhost:3000/products
```
Response header:
```http
HTTP/1.1 200 OK
X-Cache: MISS
...
```

### Second Request (Cache HIT)
```bash
curl -i http://localhost:3000/products
```
Response header:
```http
HTTP/1.1 200 OK
X-Cache: HIT
...
```

### Clear Cache and Retry
```powershell
java -cp bin com.cachingproxy.Main --clear-cache
```

```bash
curl -i http://localhost:3000/products
```
Response header:
```http
HTTP/1.1 200 OK
X-Cache: MISS
...
```
