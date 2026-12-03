# Commands Reference

Run from the repository root with Java 17, Maven, Docker, k3d and kubectl available. On macOS select Java 17 with `export JAVA_HOME="$(/usr/libexec/java_home -v 17)"; export PATH="$JAVA_HOME/bin:$PATH"`.

```sh
mvn -B verify
java -jar target/cadlab10-1.0.0.jar
curl -fsS http://localhost:8080/healthz
curl -fsS http://localhost:8080/api/v1/status
```

For container, k3d startup and shutdown, use [CLEANUP.md](CLEANUP.md). After the k3d service is port-forwarded to 8081:

```sh
kubectl --context k3d-local-cicd get pods -l app=cadlab10
curl -fsS http://127.0.0.1:8081/healthz
curl -fsS http://127.0.0.1:8081/api/v1/status
kubectl --context k3d-local-cicd set image deployment/cadlab10 app=cadlab10:deliberately-missing
kubectl --context k3d-local-cicd rollout status deployment/cadlab10 --timeout=45s
kubectl --context k3d-local-cicd get pods -l app=cadlab10
kubectl --context k3d-local-cicd rollout undo deployment/cadlab10
kubectl --context k3d-local-cicd rollout status deployment/cadlab10 --timeout=180s
```

Local quality-gate reproduction, with a clean worktree:

```sh
git switch experiment10-quality-gate
mvn -B verify  # Expected to fail.
git switch main
mvn -B verify
```

The failure branch intentionally contains broken tests. Publishing it would trigger the workflow; do not push without explicit permission.
