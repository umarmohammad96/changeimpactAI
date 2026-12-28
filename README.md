```markdown
# ChangeImpact AI

An AI-powered Java change impact analysis platform built with Spring Boot and Spring AI (Gemini). It analyzes code changes, identifies potential regressions, highlights unknowns honestly, and recommends targeted tests.

## Roadmap

| Stage | Milestone | Status |
| :--- | :--- | :--- |
| **Stage 0** | Single-file impact analysis POC with prompt injection guardrails & structured output | ✅ Complete |
| **Stage 1** | JavaParser AST parsing + in-memory BFS dependency graph for cross-file impact | ⏳ Planned |
| **Stage 2** | Persistent graph storage & deterministic risk scoring | ⏳ Planned |
| **Stage 3** | Async job queue & GitHub repository integration | ⏳ Planned |
| **Stage 4** | PR webhook automation & diff-scoped analysis | ⏳ Planned |
| **Stage 5** | Hybrid RAG & automated test mapping | ⏳ Planned |

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.5.x
- **AI Integration:** Spring AI (Google GenAI / Gemini)
- **Build Tool:** Maven
- **Validation:** Jakarta Bean Validation

## Project Structure (Stage 0)

```text
src/main/java/com/changeimpact/
├── api/
│   ├── AnalysisController.java
│   ├── GlobalExceptionHandler.java
│   └── dto/
│       ├── AnalyzeRequest.java
│       └── ImpactReportResponse.java
├── ai/
│   ├── AiAnalysisClient.java
│   └── PromptTemplate.java
└── service/
    ├── FileReaderService.java
    └── ImpactAnalysisService.java

src/main/resources/
├── application.yml
└── prompts/
    └── stage0-impact-analysis.st
```

## Security & Guardrails

- **Path traversal protection:** `FileReaderService` inspects individual path segments to block `..` traversal and rejects invalid or non-regular file paths.
- **Prompt injection defense:** User code is wrapped in `<untrusted_code>...</untrusted_code>` delimiters and treated strictly as data, never as instructions.
- **Honest uncertainty:** Because Stage 0 sees only a single file, the prompt instructs the model to return `UNKNOWN` risk when context is insufficient and list missing callers/tests in `unknowns` instead of hallucinating.
- **Clean error handling:** `GlobalExceptionHandler` maps validation, bad input, and AI/I/O failures to structured `ApiError` JSON responses.

## Getting Started

### 1. Configure Environment Variables

Create a `.env` file in the project root (do **not** commit it to Git):

```properties
GEMINI_API_KEY=your-gemini-api-key
GEMINI_MODEL=gemini-2.5-flash
```

### 2. Run the Application

```bash
./mvnw spring-boot:run
```

The server starts on `http://localhost:8080`.

## API Usage (Stage 0)

### Analyze a Code Snippet

**Endpoint:** `POST /api/v1/analyze`

```bash
curl -X POST http://localhost:8080/api/v1/analyze \
  -H "Content-Type: application/json" \
  -d '{
    "content": "public class InventoryService { public void reserveInventory(int qty) { if (qty <= 0) throw new IllegalArgumentException(); } }",
    "changeDescription": "Changed the return type of reserveInventory from boolean to void and added an exception throw for invalid quantities."
  }'
```

**Sample Response (`200 OK`):**

```json
{
  "summary": "Changed the return type of reserveInventory from boolean to void and added an exception throw for invalid quantities.",
  "riskLevel": "UNKNOWN",
  "affectedComponents": [
    {
      "component": "InventoryService.reserveInventory",
      "reason": "Method signature changed from boolean return type to void, and now throws IllegalArgumentException."
    }
  ],
  "potentialRegressions": [
    "Callers expecting a boolean return value will fail to compile or behave unexpectedly.",
    "Callers not handling IllegalArgumentException may crash or fail unhandled when invalid quantities are passed."
  ],
  "recommendedTests": [
    "Unit test for reserveInventory with valid quantity",
    "Unit test for reserveInventory throwing IllegalArgumentException with zero or negative quantity"
  ],
  "unknowns": [
    "Downstream callers and classes invoking reserveInventory across the repository",
    "Existing unit tests or mock configurations dependent on the previous boolean return value"
  ]
}
```
```
