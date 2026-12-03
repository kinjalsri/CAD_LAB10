# Verification Log

Date: 2026-12-03. Results below are from local execution; remote CI was not triggered.

| Check                              | Observed result                                                                                                |
| ---------------------------------- | -------------------------------------------------------------------------------------------------------------- |
| Java/Maven                         | Java 17.0.12; Maven 3.9.10, explicitly run with Java 17                                                        |
| `mvn -B verify`                    | BUILD SUCCESS; 2 tests, 0 failures, 0 errors, 0 skipped                                                        |
| Direct JAR endpoints               | `/healthz` and `/api/v1/status`: `{"status":"UP"}`                                                             |
| `docker build -t cadlab10:local .` | Successful multi-stage build                                                                                   |
| Container identity                 | `uid=10001(appuser) gid=10001(appuser)`; image configured user `appuser`; container Java 17.0.21.1             |
| Container endpoints                | Both returned `{"status":"UP"}`                                                                                |
| k3d deployment                     | `local-cicd`; rollout successful; 2/2 replicas ready                                                           |
| Kubernetes smoke test              | Both endpoints returned `{"status":"UP"}` on `127.0.0.1:8081`                                                  |
| Controlled rollout failure         | `cadlab10:deliberately-missing` produced `ImagePullBackOff`; rollout timed out after 45 seconds                |
| Rollback                           | `kubectl rollout undo` succeeded; image `cadlab10:local`, 2/2 ready; both endpoints returned `{"status":"UP"}` |
| Controlled test failure            | Local `experiment10-quality-gate` commit `201f441`: 2 tests, 1 failure, expected `DOWN`, actual `UP`           |
| Restored test suite                | Main branch `mvn -B verify`: BUILD SUCCESS; 2 tests passed                                                     |
| YAML syntax                        | Workflow and both Kubernetes manifests parsed successfully with Ruby YAML                                      |
| GitHub Actions / GHCR              | Not run or published; explicit permission required                                                             |

## Cleanup verification

- The experiment application container was stopped and removed; `cadlab10:local` was removed.
- `k3d cluster delete local-cicd` succeeded; `k3d cluster list` showed no clusters.
- `docker ps` and `docker ps -a` showed no experiment containers. Pre-existing unrelated containers were preserved, including the running `isms-pgadmin`.
- Docker network and volume listings showed no `k3d-local-cicd` network or volume.
- `lsof` showed no listeners on ports 8081, 18080 or 18081. The recorded Java PID and matching application/port-forward processes were absent.
- Docker Desktop and downloaded shared base images were left in place.
