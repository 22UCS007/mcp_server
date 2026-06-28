# Build Monitor — Single-tool MCP Server (Java / Spring AI)

A minimal MCP server with **one tool** that fetches build data from the Build
Portal site. It calls the portal's `POST /build/api/status-check`; the portal
does the Jenkins/Bitbucket work and returns everything in one response.

Built with Spring Boot + Spring AI's MCP server starter. The MCP endpoint is
served over HTTP (SSE) so Cursor connects to it by URL.

## The tool

`get_build_status(product, branch, jobNames?)`

Returns the portal's response, where each job in `results` has `job_name`,
`group`, `status`, `built_version`, `parent_version`, `bom_version`,
`bom_status`, `build_number`, `build_url`, plus top-level context fields.

## Layout

```
build-monitor-mcp/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env                         # BUILD_PORTAL_BASE_URL, JENKINS_USER/TOKEN, HTTP_VERIFY_SSL
└── src/main/
    ├── java/com/example/buildmonitor/
    │   ├── BuildMonitorApplication.java      # startup + tool registration
    │   ├── BuildPortalProperties.java        # config (env-backed)
    │   └── BuildStatusService.java           # the @Tool: get_build_status
    └── resources/application.yml             # server port + MCP endpoints
```

## Run with Docker (recommended)

```powershell
cd C:\path\to\build-monitor-mcp
docker compose up -d --build
docker compose logs -f
```

The container builds the jar and runs it, listening on port 8000.

## Run locally without Docker

```powershell
mvn spring-boot:run
```

## Point Cursor at it

In `%USERPROFILE%\.cursor\mcp.json` (use the host's IP instead of 127.0.0.1 if
the container runs on another machine):

```json
{
  "mcpServers": {
    "build-monitor": {
      "url": "http://127.0.0.1:8000/sse"
    }
  }
}
```

Reload MCP in Cursor, then in an Agent chat:

> Use `get_build_status` for nwp on develop.

## Notes

- The machine running the container must be able to reach `BUILD_PORTAL_BASE_URL`.
- Use a Jenkins **API token**, not your password. `.env` is gitignored.
- Read-only: the only request issued is the status-check POST.
