# Caching Proxy Server CLI

A lightweight, modular CLI caching proxy server built in Java, based on the [roadmap.sh Caching Server Project](https://roadmap.sh/projects/caching-server).

The caching proxy forwards HTTP client requests to an origin server, caches the responses in memory (LRU eviction), and serves subsequent identical requests directly from cache.

---

## Features

- **CLI Interface**: Start the proxy server or clear the cache using clean CLI arguments.
- **Cache Hit / Miss Identification**:
  - `X-Cache: MISS` – Fetched from the origin server, including requests that bypass caching.
  - `X-Cache: HIT` – Returned directly from cache without contacting the origin server.
- **Cache Eviction**: Automatic LRU (Least Recently Used) cache eviction when capacity is reached.
- **Cache TTL**: Entries expire 60 seconds after being stored. Cache hits do not extend the TTL. Expired entries are removed on access, insertion, or size checks.
- **Shared Cache Policy**: Requests with Authorization or Cookie bypass both cache reads and writes. Responses with Set-Cookie or Cache-Control private/no-store/no-cache are not stored.
- **Clean & Balanced OOP Architecture**:
  - Divided into CLI, Server, Cache, and Model packages.
  - Uses Java Virtual Threads for request handling.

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
│   │   └── CachedResponse.java            # Response data (status, headers, body)
│   ├── cache/
│   │   ├── CacheManager.java              # Thread-safe LRU cache with TTL
│   │   └── CachePolicy.java               # Shared cache eligibility rules
│   └── server/
│       ├── OriginForwarder.java           # HTTP client forwarding requests to origin server
│       └── ProxyServer.java               # Embedded HttpServer coordinating HIT/MISS flow
├── src/test/java/com/cachingproxy/         # Unit, HTTP integration, and CLI tests
├── .github/workflows/ci.yml                # Build and test on JDK 21
├── pom.xml                                # Maven build and test configuration
└── README.md
```

---

## Prerequisites

- **Java Development Kit (JDK) 21+**.
- **Apache Maven 3.9+** for the Maven commands below.
- No external runtime dependencies; JUnit is used only for tests.

---

## How to Build & Run

### Maven (recommended)

```powershell
mvn verify
java -jar target/caching-proxy-1.0.0.jar --port 3000 --origin http://dummyjson.com
java -jar target/caching-proxy-1.0.0.jar --clear-cache --port 3000
```

`mvn test` runs the test suite. `mvn verify` also packages the executable JAR.
You can still compile and run directly with the JDK as shown below.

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

## Automated tests

```powershell
mvn test
```

- `CacheManagerTest`: TTL boundaries, no renewal on HIT, replacement, LRU, expired-entry cleanup, clear, input validation, and concurrent operations.
- `CachePolicyTest`: methods, status codes, case-insensitive header names and directives, sensitive requests, and excluded responses.
- `ProxyServerTest`: a local fake origin verifies MISS/HIT, TTL refresh, separate query strings, bypass behavior, token/cookie isolation between users, excluded response headers, and the clear-cache endpoint.
- `MainTest`: runs the CLI in a separate Java process to verify POST, saved-port discovery, success, HTTP failure, connection failure, and exit codes.

Tests use automatically assigned ports, temporary port files, and a controllable clock. They do not contact public APIs or sleep to wait for TTL expiration. GitHub Actions runs `mvn verify` on JDK 21 for pushes and pull requests.

## Cache policy and limits

Only GET requests with a final response status of 200 are eligible for storage. Requests with Authorization, Cookie, Range, conditional headers (If-Match, If-None-Match, If-Modified-Since, If-Unmodified-Since, If-Range), or Cache-Control no-cache/no-store bypass both reads and writes. The original request is still forwarded, and the response is returned normally with `X-Cache: MISS`.

Responses containing Set-Cookie, Vary, or Cache-Control private/no-cache/no-store are never stored. Vary responses are excluded because this project does not maintain separate cache entries for header variants. These conservative rules prevent known personalized responses from entering the shared cache; the proxy does not authenticate users or infer personalization that the origin does not signal.

This is an educational cache, not a complete HTTP caching implementation: it uses a fixed 60-second TTL rather than interpreting all freshness directives such as max-age, Expires, or revalidation. Capacity defaults to 100 entries and does not limit bytes. Concurrent misses for the same key may still make multiple origin requests.
