# Screenshot Checklist

No screenshots have been captured. Recreate local resources using [CLEANUP.md](CLEANUP.md) before capturing runtime evidence.

- [ ] Passing Maven test summary.
- [ ] Both endpoint responses.
- [ ] Running container and `id` showing `appuser`.
- [ ] Two ready k3d pods and service.
- [ ] Both responses through localhost:8081.
- [ ] Failed rollout and `ImagePullBackOff` with healthy prior replicas.
- [ ] Successful rollback and restored endpoint.
- [ ] Local deliberate test failure and restored passing tests.
- [ ] After authorization only: GitHub Actions failing test job and skipped downstream jobs.
- [ ] After authorization only: successful three-job workflow and SHA-tagged GHCR package.
- [ ] Final cleanup checks showing experiment resources absent.