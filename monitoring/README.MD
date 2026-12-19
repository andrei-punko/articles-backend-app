# Monitoring stack (Prometheus & Grafana)

Application exposes metrics via Spring Boot Actuator and Micrometer.

## Start monitoring stack:

### Using bat script (Windows):

From project [root](..) folder:

    run-monitoring.bat

### Or manually:

From [monitoring](.) folder:

    docker compose up -d

## Services:

After starting, the following services will be available:

- **Prometheus**: http://localhost:9090
  - Scrapes metrics from application at `http://host.docker.internal:8099/actuator/prometheus`
  - Adds `application="articles-backend-app"` label to scraped metrics
  - Scrape interval: 5 seconds
  - Alert rules sent to Alertmanager: `ArticlesBackendAppDown`,
    `ArticlesBackendAppHighErrorRate`, `ArticlesBackendAppHighLatency`,
    `ArticlesBackendAppHighHeapUsage`

- **Alertmanager**: http://localhost:9093
  - Receives Prometheus alerts and groups them by `alertname` and `application`
  - Uses a default receiver without external notifications; add email/webhook
    receivers in `config/alertmanager.yml` if needed

- **Grafana**: http://localhost:3000
  - Default credentials: `admin` / `admin` (override password with `GRAFANA_ADMIN_PASSWORD`)
  - Pre-configured datasource: Prometheus (UID `prometheus`)
  - Pre-configured dashboards:
    - Articles Backend — JVM & Runtime (HTTP, JVM memory/GC/threads, HikariCP, JDBC, Tomcat, Logback)
    - Articles Backend — Throughput & SLA (throughput, latency percentiles, error rates, 50ms SLA)
  - Provisioning files are mounted read-only; data is stored in named Docker volumes

## Application metrics endpoints:

- Health check: http://localhost:8099/actuator/health
- Prometheus metrics: http://localhost:8099/actuator/prometheus

**Note**: Make sure the application is running on port 8099 before starting the monitoring stack.

## Destroy monitoring containers and volumes (with stored data):

From [monitoring](.) folder:

    docker compose down --volumes
