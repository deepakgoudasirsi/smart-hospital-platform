# Kubernetes Deployment

## Prerequisites

- kubectl configured
- Docker images built and tagged locally (or pushed to a registry)

## Build images

```bash
cd ..
mvn clean package -DskipTests

docker build -f auth-service/Dockerfile -t smart-hospital/auth-service:1.0.0 .
docker build -f patient-service/Dockerfile -t smart-hospital/patient-service:1.0.0 .
docker build -f appointment-service/Dockerfile -t smart-hospital/appointment-service:1.0.0 .
docker build -f api-gateway/Dockerfile -t smart-hospital/api-gateway:1.0.0 .
docker build -f frontend/Dockerfile -t smart-hospital/frontend:1.0.0 ./frontend
```

## Deploy

```bash
kubectl apply -f namespace.yaml
kubectl apply -f configmap.yaml
kubectl apply -f secret.yaml
kubectl apply -f postgres.yaml
kubectl apply -f redis-kafka.yaml
kubectl apply -f microservices.yaml
kubectl apply -f ingress.yaml   # optional, requires NGINX Ingress Controller
```

## Access

- API Gateway: `kubectl port-forward svc/api-gateway 8080:80 -n smart-hospital`
- Frontend: `kubectl port-forward svc/frontend 3000:80 -n smart-hospital`

Add to `/etc/hosts`: `127.0.0.1 hospital.local` when using Ingress.
