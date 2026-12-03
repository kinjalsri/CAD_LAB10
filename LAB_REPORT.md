# Experiment 10 Laboratory Report

## Objective

Implement and verify a Java 17 Spring Boot application, a multi-stage Docker image, a GitHub Actions quality gate and GHCR publication pipeline, and a two-replica k3d deployment with rollback.

## Implementation

- Spring Boot 3.2.5, Maven, JUnit 5 and MockMvc; stateless status and health endpoints return HTTP 200 and `{"status":"UP"}`.
- Docker builds a Java 17 application in a Maven stage and runs it in a JRE stage as `appuser` (UID/GID 10001).
- GitHub Actions defines `unit-test`, `build-and-push`, and `deploy-k3d`, with sequential `needs` dependencies and SHA-tagged GHCR images. Publication uses `GITHUB_TOKEN`.
- Kubernetes uses two replicas, RollingUpdate with `maxUnavailable: 0` and `maxSurge: 1`, readiness/liveness checks on `/healthz`, CPU 100m/500m and memory 192Mi/384Mi requests/limits.
- The deployment runs as UID 10001, disables privilege escalation, and drops Linux capabilities.

## Local results

On 2026-12-03, `mvn -B verify` passed two tests under Java 17; the packaged JAR served both endpoints. The Docker image built and served both endpoints; `id` confirmed `uid=10001(appuser) gid=10001(appuser)`.

The k3d `local-cicd` cluster ran two ready replicas. Both endpoints responded through `localhost:8081`. Updating the deployment to nonexistent image `cadlab10:deliberately-missing` caused an `ImagePullBackOff` and a rollout timeout; rollback restored `cadlab10:local`, two ready replicas, and both endpoints.

On local branch `experiment10-quality-gate`, changing one expected status to `DOWN` made `mvn -B verify` fail with one failure out of two tests. The passing code was restored on `main` and both tests passed again.

## Pending remote evidence

No GitHub push, GHCR publication, or remote workflow was performed. Therefore the actual failed `unit-test` job, skipped downstream jobs, successful remote pipeline, and GHCR image are not yet verified. Their execution requires explicit permission to publish. The dependency configuration is present, but local test failure is not proof of GitHub job results. Screenshots have not been captured; see [SCREENSHOT_CHECKLIST.md](SCREENSHOT_CHECKLIST.md).

## Cleanup

The experiment container and image, local k3d cluster, cluster network and volume, Java process and port-forward were removed or stopped. The specified ports were verified free; unrelated Docker resources were preserved. See [VERIFICATION_LOG.md](VERIFICATION_LOG.md) for evidence and [CLEANUP.md](CLEANUP.md) for restart and manual cleanup commands.
