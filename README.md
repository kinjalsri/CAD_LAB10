FIRST MD FILE x

# Experiment 10: CI/CD Pipeline

Stateless Java 17 / Spring Boot 3.2.5 REST service, packaged with Maven and Docker and deployed to k3d. Both `GET /api/v1/status` and `GET /healthz` return `{"status":"UP"}`.

## Verify locally

Use a Java 17 `JAVA_HOME`, then run `mvn -B verify`. See [COMMANDS.md](COMMANDS.md) for container, Kubernetes, failure-gate, and rollback commands. See [CLEANUP.md](CLEANUP.md) for restart and cleanup instructions for Linux/WSL and PowerShell.

The workflow runs tests, publishes `ghcr.io/<owner>/<repository>:<commit-sha>`, then deploys that image to a disposable k3d cluster. GHCR authentication uses `GITHUB_TOKEN` with job-scoped package permissions. The registry package must be accessible to the repository workflow.

The local branch `experiment10-quality-gate` contains an intentionally failing test. GitHub Actions and GHCR have not been run or published without explicit permission. See [LAB_REPORT.md](LAB_REPORT.md), [VERIFICATION_LOG.md](VERIFICATION_LOG.md), and [SCREENSHOT_CHECKLIST.md](SCREENSHOT_CHECKLIST.md).
