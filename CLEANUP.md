# Cleanup and Restart

Run commands from this repository. Only delete `local-cicd` or `k3d-local-cicd` when you created them for this experiment; do not delete pre-existing resources. Do not stop Docker Desktop or unrelated containers. These commands do not remove source files or Git history. Ports 8080, 8081 and 18080 must be free where used.

## Restart: macOS, Linux or WSL

Set `JAVA_HOME` to Java 17. On macOS: `export JAVA_HOME="$(/usr/libexec/java_home -v 17)"; export PATH="$JAVA_HOME/bin:$PATH"`.

```sh
mvn -B verify
java -jar target/cadlab10-1.0.0.jar --server.port=18081 &
APP_PID=$!
docker build -t cadlab10:local .
docker run -d --name cadlab10-experiment -p 127.0.0.1:18080:8080 cadlab10:local
k3d cluster create local-cicd --wait --timeout 180s
k3d image import cadlab10:local -c local-cicd
kubectl --context k3d-local-cicd apply -f k8s/
kubectl --context k3d-local-cicd rollout status deployment/cadlab10 --timeout=180s
kubectl --context k3d-local-cicd port-forward service/cadlab10 8081:80 --address 127.0.0.1 &
PF_PID=$!
curl -fsS http://127.0.0.1:8081/healthz
curl -fsS http://127.0.0.1:8081/api/v1/status
```

Wait for the port-forward startup before the curl commands. Retain the same shell for `$APP_PID` and `$PF_PID`.

## Stop and verify: macOS, Linux or WSL

```sh
kill "$APP_PID" "$PF_PID"
docker rm -f cadlab10-experiment
k3d cluster delete local-cicd
docker image rm cadlab10:local
docker network ls --filter name='^k3d-local-cicd$'
# Only if the experiment-owned network remains and is unused:
docker network rm k3d-local-cicd
docker ps
docker ps -a
k3d cluster list
lsof -nP -iTCP:8081 -sTCP:LISTEN
lsof -nP -iTCP:18081 -sTCP:LISTEN
```

If the shell has changed, identify the specific Java and port-forward PIDs using `lsof` or `ps` before stopping them. An absent container, image, network, listener or process can cause an individual cleanup command to report an error; verify its absence. Do not use global Docker prune commands.

## Restart: Windows PowerShell

Set `JAVA_HOME` and `PATH` to a Java 17 JDK before running:

```powershell
mvn -B verify
$App = Start-Process java -ArgumentList '-jar','target/cadlab10-1.0.0.jar','--server.port=18081' -PassThru
docker build -t cadlab10:local .
docker run -d --name cadlab10-experiment -p 127.0.0.1:18080:8080 cadlab10:local
k3d cluster create local-cicd --wait --timeout 180s
k3d image import cadlab10:local -c local-cicd
kubectl --context k3d-local-cicd apply -f k8s/
kubectl --context k3d-local-cicd rollout status deployment/cadlab10 --timeout=180s
$Forward = Start-Process kubectl -ArgumentList '--context','k3d-local-cicd','port-forward','service/cadlab10','8081:80','--address','127.0.0.1' -PassThru
curl.exe -fsS http://127.0.0.1:8081/healthz
curl.exe -fsS http://127.0.0.1:8081/api/v1/status
```

Wait for the port-forward startup before the curl commands; retain the session for `$App` and `$Forward`.

## Stop and verify: Windows PowerShell

```powershell
Stop-Process -Id $App.Id,$Forward.Id
docker rm -f cadlab10-experiment
k3d cluster delete local-cicd
docker image rm cadlab10:local
docker network ls --filter 'name=^k3d-local-cicd$'
# Only if the experiment-owned network remains and is unused:
docker network rm k3d-local-cicd
docker ps
docker ps -a
k3d cluster list
Get-NetTCPConnection -LocalPort 8081,18081 -State Listen -ErrorAction SilentlyContinue
```

If the PowerShell session has changed, identify the specific PIDs using `Get-NetTCPConnection` and `Get-Process` before stopping them. A missing resource may make an individual removal command report an error; verify its absence.
