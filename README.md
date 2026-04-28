# Person-service (version Kubernetes + Balanceador de carga)

Servicio Spring Boot adaptado al taller de Sistemas Distribuidos (UPTC,
2026-1) para correr detras de un Nginx Ingress Controller en K8s.

## Cambios principales respecto al original

1. **`pom.xml`**:
   - Se reemplaza `spring-boot-starter-webmvc` (no existe) por `spring-boot-starter-web`.
   - Se reemplaza `spring-boot-starter-webmvc-test` (no existe) por `spring-boot-starter-test`.
   - Se baja la version de Spring Boot de `4.0.2` a `3.3.5` (estable).
   - Se anaden `spring-boot-starter-actuator` (probes K8s) y `spring-boot-starter-validation`.
2. **Paginacion en `GET /people`**: por defecto 20, tope 100, soporta `?page=`, `?size=`, `?sort=`.
3. **Logs visibles** con `kubectl logs`. Cada log lleva el nombre del pod.
4. **Validacion** con `@Valid` + `GlobalExceptionHandler`.
5. **Dockerfile multi-stage** (Maven build + JRE alpine, usuario no-root).
6. **HikariCP** con `max-size=2` por pod (segun el diagrama).
7. **Manifiestos K8s en `k8s/`** con targetPort 8081, probes, env vars, rate limiting en Ingress.

## Endpoints

| Metodo | Ruta                                   | Descripcion                         |
|--------|----------------------------------------|-------------------------------------|
| GET    | `/people?page=0&size=20&sort=id,asc`   | Lista paginada                      |
| POST   | `/people`                              | Crea una persona (con validacion)   |
| GET    | `/people/whoami`                       | Nombre del pod que responde         |
| GET    | `/actuator/health/liveness`            | Probe de vida                       |
| GET    | `/actuator/health/readiness`           | Probe de listo                      |

## Despliegue paso a paso

### 1. Construir la imagen

```bash
docker build -t myservicio:v10 .
# o con containerd directamente:
# nerdctl --namespace k8s.io build -t myservicio:v10 .
```

### 2. Instalar Nginx Ingress Controller (si no lo tienes)

```bash
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.11.2/deploy/static/provider/baremetal/deploy.yaml
kubectl get pods -n ingress-nginx
```

### 3. Ajustar BD

Edita `k8s/01-config.yaml` (DB_HOST, etc.) y `k8s/02-postgres-externalname.yaml`.

### 4. Aplicar

```bash
kubectl apply -f k8s/01-config.yaml
kubectl apply -f k8s/02-postgres-externalname.yaml
kubectl apply -f k8s/03-myservicio.yaml
```

### 5. /etc/hosts

```bash
echo "<IP_NODO> myservicio.local" | sudo tee -a /etc/hosts
```

### 6. Probar

```bash
# health
curl http://myservicio.local/actuator/health

# round-robin entre pods
for i in {1..6}; do curl -s http://myservicio.local/people/whoami; echo; done

# crear
curl -X POST http://myservicio.local/people \
  -H 'Content-Type: application/json' \
  -d '{"name":"Daniel","lastName":"Perez","age":21}'

# listar paginado
curl 'http://myservicio.local/people?page=0&size=10&sort=id,desc'

# tope: aunque pidas 9999, devuelve maximo 100
curl 'http://myservicio.local/people?size=9999'
```

### 7. Logs de todas las replicas juntas

```bash
kubectl logs -l app=myservicio -f --prefix=true --tail=50
```

### 8. Escalar

```bash
kubectl scale rs myservicio-replicaset --replicas=5
```
