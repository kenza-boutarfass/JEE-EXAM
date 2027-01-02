# Déploiement Cloud / VM & Kubernetes (Bonus BankCore)

## 1. Déploiement Kubernetes (Minikube / Kind)

### Avec manifestes natifs (`kubectl`)
```bash
kubectl apply -f infra/k8s/bankcore-all.yaml
kubectl -n bankcore get pods,svc
```

### Avec le Chart Helm (HPA + Ingress inclus)
```bash
helm upgrade --install bankcore ./infra/helm/bankcore --namespace bankcore --create-namespace
kubectl -n bankcore get hpa,ingress,pods
```

## 2. Tracing distribué (OpenTelemetry + Jaeger) & Logs centralisés (Loki + Promtail)
```bash
docker compose -f docker-compose.yml -f docker-compose.apps.yml -f docker-compose.bonus.yml up -d
```
- **Jaeger UI** : `http://127.0.0.1:16686` (collecteur OTLP `4317` / `4318`)
- **Loki API** : `http://127.0.0.1:3100` (alimenté automatiquement par `promtail` sur les logs JSON `D-14`)
- **Grafana unifié** : `http://127.0.0.1:3001` (datasources **Prometheus + Loki + Jaeger** pré-provisionnées)

## 3. Déploiement sur VM Cloud (Ubuntu 24.04 — Oracle Cloud Always Free / AWS / VPS)
```bash
chmod +x infra/deploy/deploy-vm.sh
IMAGE_TAG=v1.0.0 GHCR_OWNER=kenza-boutarfass ./infra/deploy/deploy-vm.sh
```
Le script installe Docker, configure le pare-feu UFW (`22`, `8443`, `8083`), récupère les images GHCR publiées (`docker-compose.prod.yml`) et démarre toute la plateforme sans reconstruction locale.
