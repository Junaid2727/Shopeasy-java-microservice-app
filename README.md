# 🛒 ShopEasy Microservices

> A production-style Java microservices e-commerce backend built from scratch and deployed on Azure AKS with full CI/CD and monitoring.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![Docker](https://img.shields.io/badge/Docker-Containerized-blue)
![Kubernetes](https://img.shields.io/badge/Kubernetes-AKS-326CE5)
![Azure](https://img.shields.io/badge/Azure-DevOps-0078D4)
![Prometheus](https://img.shields.io/badge/Prometheus-Monitoring-E6522C)
![Grafana](https://img.shields.io/badge/Grafana-Dashboards-F46800)

---

## 📌 Project Overview

ShopEasy is a Java-based microservices e-commerce backend application built from scratch. The goal of this project is to gain hands-on experience with modern DevOps practices including:

- Microservices architecture with Spring Boot
- Containerization with Docker
- Kubernetes orchestration on Azure AKS
- CI/CD automation with Azure Pipelines
- Production monitoring with Prometheus and Grafana

**Live Public IP:** `http://20.75.169.50`

---

## 🏗️ Architecture

```
                        Internet
                           │
                    ┌──────▼──────┐
                    │ API Gateway  │  Port 80 (LoadBalancer)
                    │   :8080      │  Public IP: 20.75.169.50
                    └──────┬──────┘
                           │ Routes traffic
          ┌────────────────┼────────────────┐
          │                │                │
   ┌──────▼──────┐  ┌──────▼──────┐  ┌──────▼──────┐
   │   Product   │  │    Order    │  │    User     │
   │   Service   │  │   Service   │  │   Service   │
   │   :8081     │  │   :8082     │  │   :8083     │
   │ (ClusterIP) │  │ (ClusterIP) │  │ (ClusterIP) │
   └─────────────┘  └──────┬──────┘  └─────────────┘
                           │
                    calls Product
                    Service for
                    price lookup
```

---

## 🔧 Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| Language | Java 17 | Core programming language |
| Framework | Spring Boot 3.x | REST API development |
| Gateway | Spring Cloud Gateway | API routing and load balancing |
| Database | H2 (in-memory) | Lightweight database per service |
| ORM | Spring Data JPA | Database operations |
| Metrics | Micrometer + Prometheus | Expose metrics for monitoring |
| Build Tool | Maven 3.8 | Dependency management and build |
| Container | Docker | Package apps into containers |
| Registry | Azure Container Registry | Store Docker images privately |
| Orchestration | Azure AKS (Kubernetes) | Run containers in production |
| CI/CD | Azure Pipelines | Automate build and deployment |
| Monitoring | Prometheus + Grafana | Metrics collection and dashboards |

---

## 📦 Microservices

### 1. API Gateway (Port 8080)
- Single entry point for all external traffic
- Routes requests to correct microservices
- Uses Spring Cloud Gateway with path predicates
- Exposed as LoadBalancer service (public IP)

### 2. Product Service (Port 8081)
- Full CRUD REST API for products
- H2 in-memory database with JPA
- Endpoints: `GET/POST/PUT/DELETE /api/products`

### 3. Order Service (Port 8082)
- Creates and manages orders
- Inter-service communication with Product Service via WebClient
- Auto-calculates total price by fetching product details
- Endpoints: `GET/POST /api/orders`

### 4. User Service (Port 8083)
- User registration and login
- Mock JWT token generation on login
- Endpoints: `POST /api/users/register`, `POST /api/users/login`

---

## 🚀 Project Progress

| Step | Status | Description |
|---|---|---|
| Step 1: Source Code | ✅ Done | 4 Spring Boot microservices written from scratch |
| Step 2: Dockerfiles | ✅ Done | 2-stage Docker builds for all 4 services |
| Step 3: Docker Compose | ✅ Done | All 4 services run with one command locally |
| Step 4: Azure Repos | ✅ Done | Code pushed to Azure DevOps repository |
| Step 5: ACR + AKS | ✅ Done | Azure infrastructure created and configured |
| Step 6: K8s Manifests | ✅ Done | Deployments, Services, ConfigMap deployed |
| Step 7: Azure Pipelines | ✅ Done | CI/CD pipelines with rolling updates |
| Step 8: Prometheus + Grafana | ✅ Done | Full monitoring stack deployed on AKS |

---

## ☁️ Azure Infrastructure

| Resource | Name | Details |
|---|---|---|
| Resource Group | shopeasy-rg | eastus region |
| Container Registry | shopeasyacr.azurecr.io | Basic SKU |
| AKS Cluster | shopeasy-aks | 1 node, Standard_DC2s_v3 |
| Agent VM | azureagent | Self-hosted pipeline agent |
| Public IP (App) | 20.75.169.50 | API Gateway external IP |
| Public IP (Grafana) | 20.102.38.91 | Grafana dashboard external IP |

---

## 🐳 Docker

### Multi-Stage Build
All 4 services use optimized 2-stage Dockerfiles:

```dockerfile
# Stage 1 - Build
FROM maven:3.8-openjdk-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2 - Run
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Result:** ~300MB images instead of ~900MB (saves 600MB per image!)

### Run Locally with Docker Compose

```bash
# Start all services
docker-compose up

# Stop all services
docker-compose down
```

---

## ☸️ Kubernetes

### Folder Structure

```
k8s/
├── configmap.yaml
├── product-service-deployment.yaml
├── order-service-deployment.yaml
├── user-service-deployment.yaml
├── api-gateway-deployment.yaml
└── monitoring/
    ├── namespace.yaml
    ├── prometheus-config.yaml
    ├── prometheus-deployment.yaml
    └── grafana-deployment.yaml
```

### Deploy Application to AKS

```bash
# Connect to AKS
az aks get-credentials --resource-group shopeasy-rg --name shopeasy-aks

# Apply all manifests
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/product-service-deployment.yaml
kubectl apply -f k8s/order-service-deployment.yaml
kubectl apply -f k8s/user-service-deployment.yaml
kubectl apply -f k8s/api-gateway-deployment.yaml

# Verify pods are running
kubectl get pods
kubectl get services
```

### Deploy Monitoring Stack

```bash
kubectl apply -f k8s/monitoring/namespace.yaml
kubectl apply -f k8s/monitoring/prometheus-config.yaml
kubectl apply -f k8s/monitoring/prometheus-deployment.yaml
kubectl apply -f k8s/monitoring/grafana-deployment.yaml

# Verify monitoring pods
kubectl get pods -n monitoring
kubectl get svc -n monitoring
```

### Key Kubernetes Features Used

- **ConfigMap** — stores service URLs as environment variables
- **Liveness Probe** — restarts container if `/actuator/health` fails
- **Readiness Probe** — removes pod from load balancer if not ready
- **Resource Limits** — CPU and memory requests/limits per pod
- **Rolling Updates** — zero downtime deployments
- **Namespaces** — app in `default`, monitoring in `monitoring`

---

## 🔄 CI/CD Pipeline

4 separate pipelines with path-based triggers — one per service:

```
Push to product-service/** → product-service pipeline triggers
Push to order-service/**   → order-service pipeline triggers
Push to user-service/**    → user-service pipeline triggers
Push to api-gateway/**     → api-gateway pipeline triggers
```

### Pipeline Stages

```
Stage 1: Build
├── Compile Java code with Maven
├── Build Docker image
└── Push to ACR tagged with $(Build.BuildId)

Stage 2: Deploy
├── kubectl set image with new tag
├── AKS performs rolling update
└── kubectl rollout status (verify success)
```

### Pipeline Features
- **Self-hosted agent** on azureagent VM (Standard_DC2s_v3)
- **Build versioning** — images tagged with `$(Build.BuildId)` for rollback
- **Service connections** — `shopeasy-acr-connection`, `shopeasy-azure-connection`
- **Zero downtime** — rolling updates replace pods one by one
- **Rollback capability** — `kubectl rollout undo deployment/<service>`

---

## 📊 Monitoring

### Architecture

```
Spring Boot Services
  └── /actuator/prometheus endpoint
           │
           │ scrape every 15s
           ▼
       Prometheus (port 9090)
       ClusterIP — internal only
           │
           │ data source
           ▼
        Grafana (port 3000)
        LoadBalancer — public access
```

### Access Monitoring

```bash
# Port-forward Prometheus (for debugging)
kubectl port-forward svc/prometheus -n monitoring 9090:9090
# Open: http://localhost:9090

# Port-forward Grafana (if external IP not working)
kubectl port-forward svc/grafana -n monitoring 3000:3000
# Open: http://localhost:3000
# Login: admin / shopeasy123
```

### Grafana Dashboards

| Dashboard | ID | What it shows |
|---|---|---|
| Spring Boot Statistics | 12900 | HTTP rates, response times, error rates |
| JVM Micrometer | 4701 | Heap memory, GC pauses, thread counts |

### Metrics Monitored

- HTTP request rate per service
- Response time (p50, p95, p99 percentiles)
- JVM heap and non-heap memory usage
- GC pause duration
- Thread counts
- CPU usage per pod
- Error rate (4xx, 5xx responses)
- Active HTTP connections
- HikariCP database connection pool

---

## 🧪 Testing

All endpoints tested and verified at Local, Docker, and AKS levels:

| Endpoint | Method | Result |
|---|---|---|
| `/actuator/health` | GET | `{"status":"UP"}` |
| `/api/products` | GET | Returns product list |
| `/api/products` | POST | Creates product with id |
| `/api/users/register` | POST | User registered |
| `/api/users/login` | POST | Mock JWT token returned |
| `/api/orders` | POST | Order created, price auto-calculated |
| `/api/orders` | GET | Returns order list |

### Quick Test Commands

```bash
# Health check
curl http://20.75.169.50/actuator/health

# Create a product
curl -X POST http://20.75.169.50/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","price":999,"stock":10}'

# Register a user
curl -X POST http://20.75.169.50/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"junaid","email":"junaid@test.com","password":"pass123"}'

# Place an order
curl -X POST http://20.75.169.50/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"userId":1}'
```

---

## 📋 Quick Commands Reference

### Local Development

```bash
mvn spring-boot:run                    # Run single service
mvn clean package -DskipTests          # Build jar
docker-compose up                      # Run all with Docker
docker-compose down                    # Stop all
```

### Docker

```bash
docker build -t service-name:latest .
docker run -d -p 8081:8081 service-name:latest
docker logs service-name
docker container prune -f
```

### Kubernetes

```bash
kubectl apply -f manifest.yaml         # Apply manifest
kubectl get pods                       # List pods
kubectl get pods -w                    # Watch pods live
kubectl get services                   # List services
kubectl get all                        # Everything in default namespace
kubectl get all -n monitoring          # Everything in monitoring namespace
kubectl logs pod-name                  # View pod logs
kubectl describe pod pod-name          # Debug pod issues
kubectl rollout undo deployment/<name> # Rollback deployment
kubectl get events --sort-by=.lastTimestamp  # Recent events
```

### Azure CLI

```bash
az login
az aks get-credentials --resource-group shopeasy-rg --name shopeasy-aks
az acr login --name shopeasyacr
az acr repository list --name shopeasyacr --output table
az acr repository show-tags --name shopeasyacr --repository product-service --output table
```

---

## 🔮 Future Improvements (Step 9)

- [ ] Replace H2 with PostgreSQL (persistent database with PVC)
- [ ] Add Kubernetes Ingress Controller (replace LoadBalancer)
- [ ] Add Horizontal Pod Autoscaler (auto-scale on CPU/memory)
- [ ] Implement real JWT authentication (replace mock tokens)
- [ ] Add Kubernetes Secrets (replace plain text passwords)
- [ ] Set up Grafana alerts (email/Slack when service is down)
- [ ] Add Circuit Breaker with Resilience4j
- [ ] Add resource quotas and limit ranges

---

## 💡 Key Concepts Learned

### Java & Spring Boot
- Spring annotations: `@RestController`, `@Service`, `@Repository`, `@Entity`
- JPA/Hibernate: Entity mapping, automatic SQL generation
- Maven: `pom.xml`, dependency management, `mvn clean package`
- Spring Cloud Gateway: routing rules, path predicates, StripPrefix filter
- WebClient: reactive HTTP client for inter-service communication
- Spring Actuator: `/health`, `/prometheus` endpoints

### Docker
- Multi-stage builds: separate build and runtime stages
- Layer caching: copy `pom.xml` before source for faster rebuilds
- Docker Compose: services, networks, depends_on, healthcheck

### Kubernetes
- Core objects: Pod, Deployment, Service, ConfigMap, Namespace
- Service types: ClusterIP (internal), LoadBalancer (external)
- Health probes: livenessProbe (restart), readinessProbe (traffic)
- Rolling updates: zero downtime deployments

### Azure DevOps
- Path-based triggers: only build what changed
- Build variables: `$(Build.BuildId)` for unique image versioning
- Service connections: authenticate to ACR and AKS
- Self-hosted agents: run builds on your own VM

### Monitoring
- Prometheus pull model: scrapes `/actuator/prometheus` every 15s
- Micrometer: auto-exposes JVM and HTTP metrics in Spring Boot
- PromQL: query language for Prometheus metrics
- Grafana: connects to Prometheus and visualizes data as dashboards

---

## 👨‍💻 Author

**Junaid** — Azure AKS Microservices Journey — March 2026

*Built from scratch with zero prior Java knowledge.*
