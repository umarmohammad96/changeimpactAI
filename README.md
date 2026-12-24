# ChangeImpact AI (Stage 0)

Incremental engineering skeleton for **ChangeImpact AI** — starting intentionally small so each stage stays clear, runnable, and testable.

## Current Stage: Stage 0 — Single-File / Diff Analysis Skeleton

```text
POST /api/v1/analyze (diff / sourceCode / sandboxed filePath)
        │
        ▼
  AnalysisController (api/)
        │
        ▼
  ImpactAnalysisService (service/) ──► SourceInputResolver (size cap + path sandbox)
        │
        ▼
  ImpactAnalyzer (ai/) ──► SpringAiImpactAnalyzer (Gemini via Spring AI)
        │
        ▼
  ImpactReportResponse (JSON, analysisMode = SINGLE_FILE_HEURISTIC)
```

## Project Layout

```text
src/main/java/com/changeimpact/
├── ChangeImpactApplication.java
├── api/
│   ├── AnalysisController.java       # POST /api/v1/analyze, GET /api/v1/health
│   ├── GlobalExceptionHandler.java   # Clean 400 / 502 error JSON
│   └── dto/
│       ├── AnalyzeRequest.java
│       ├── ApiErrorResponse.java
│       └── ImpactReportResponse.java
├── config/
│   └── ChangeImpactProperties.java   # Typed app properties
├── service/
│   ├── SourceInput.java
│   ├── SourceInputResolver.java      # Raw input or sandboxed local file path
│   └── ImpactAnalysisService.java    # Orchestration boundary
└── ai/
    ├── ImpactAnalyzer.java           # Provider-agnostic interface
    ├── AiAnalysisException.java
    └── SpringAiImpactAnalyzer.java   # Spring AI ChatClient + .st template
```

## Prerequisites

- JDK 21+ (compiled with `--release 21`)
- Maven 3.9+
- A Google Gemini API key

## Run Locally

Set your API key as an environment variable (never commit it):

```powershell
$env:GEMINI_API_KEY="your_gemini_api_key"
mvn spring-boot:run
```

## Try It

Health check:

```bash
curl http://localhost:8080/api/v1/health
```

Analyze the sample diff:

```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "sourceLabel": "InventoryService.java",
    "filePath": "inventory-service-diff.txt",
    "context": "Changed return type from boolean to void and threw exception on low stock"
  }'
```

## Build & Test

Tests mock the AI analyzer so they run fast without calling Gemini:

```bash
mvn test
```

## Roadmap

- **Stage 0 (done):** Single Spring Boot app, Gemini structured output, prompt-injection delimiters, honest `unknowns` reporting.
- **Stage 1:** Add `JavaParser` AST extraction and in-memory reverse BFS dependency graph.
- **Stage 2:** PostgreSQL + Flyway, immutable commit snapshots, deterministic risk scoring.
- **Stage 3:** Async job queue using PostgreSQL `FOR UPDATE SKIP LOCKED` + separate worker.
- **Stage 4:** GitHub webhooks + incremental `git diff` + React Flow dashboard.
- **Stage 5:** `pgvector` hybrid RAG + JUnit test impact mapping.
