# Server Monitoring Tool

Herramienta centralizada de monitoreo para servidores SQL Server y Oracle.
La aplicación corre en Q70, consolida resultados en su propia base de datos
y expone una REST API completa.

---

## Requisitos

| Componente | Versión mínima |
|------------|----------------|
| Java       | 17             |
| Maven      | 3.9.x          |
| Q70        | SQL Server 2019 / acceso a puerto 1433 |
| Red        | Alcanzabilidad a todos los servidores monitoreados |

---

## Variables de entorno

```bash
# Base de datos Q70 (obligatorio)
export DB_USER=sa
export DB_PASS=tuPassword

# Clave Jasypt para cifrado de contraseñas de servidores remotos (obligatorio)
export JASYPT_PASSWORD=claveSecretaJasypt
```

---

## Compilar y ejecutar

```bash
cd server-monitoring-tool
mvn clean package -DskipTests
java -jar target/server-monitoring-tool-1.0.0.jar
```

Swagger UI disponible en: http://localhost:8080/swagger-ui.html

---

## Cómo registrar un nuevo servidor

### SQL Server

```bash
curl -s -X POST http://localhost:8080/api/v1/servers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "SQLSRV-PROD-01",
    "dbType": "SQLSERVER",
    "host": "192.168.1.10",
    "port": 1433,
    "databaseName": "master",
    "username": "monitor_user",
    "password": "contraseña_en_claro"
  }' | jq .
```

### Oracle

```bash
curl -s -X POST http://localhost:8080/api/v1/servers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ORA-PROD-01",
    "dbType": "ORACLE",
    "host": "192.168.2.20",
    "port": 1521,
    "databaseName": "ORCL",
    "username": "monitor_user",
    "password": "contraseña_en_claro"
  }' | jq .
```

> La contraseña se cifra automáticamente con Jasypt antes de persistirse.
> Los datasources dinámicos se recargan automáticamente al registrar un servidor.

---

## Cómo agregar una nueva query al catálogo

```bash
# Query exclusiva de SQL Server
curl -s -X POST http://localhost:8080/api/v1/queries \
  -H "Content-Type: application/json" \
  -d '{
    "name": "active_connections",
    "description": "Número de conexiones activas por base de datos",
    "sqlText": "SELECT DB_NAME(dbid) AS db_name, COUNT(*) AS connections FROM sys.sysprocesses WHERE dbid > 0 GROUP BY dbid",
    "targetDbType": "SQLSERVER",
    "timeoutSeconds": 15,
    "displayOrder": 2
  }' | jq .

# Query válida para AMBOS tipos de servidor
curl -s -X POST http://localhost:8080/api/v1/queries \
  -H "Content-Type: application/json" \
  -d '{
    "name": "current_timestamp_check",
    "description": "Verifica conectividad con timestamp actual",
    "sqlText": "SELECT CURRENT_TIMESTAMP AS server_time",
    "targetDbType": "BOTH",
    "timeoutSeconds": 5,
    "displayOrder": 10
  }' | jq .
```

---

## Ejemplos de curl para todos los endpoints

### Monitoring Runs

```bash
# Disparar ejecución inmediata via API
curl -s -X POST http://localhost:8080/api/v1/runs | jq .

# Listar últimas 50 ejecuciones
curl -s http://localhost:8080/api/v1/runs | jq .

# Detalle de una ejecución
curl -s http://localhost:8080/api/v1/runs/{runId} | jq .

# Resultados de una ejecución (con filtros opcionales)
curl -s "http://localhost:8080/api/v1/runs/{runId}/results?page=0&size=20" | jq .
curl -s "http://localhost:8080/api/v1/runs/{runId}/results?status=FAILED" | jq .
curl -s "http://localhost:8080/api/v1/runs/{runId}/results?queryId={queryId}&serverId={serverId}" | jq .

# Logs de ejecución de una run
curl -s "http://localhost:8080/api/v1/runs/{runId}/logs" | jq .
curl -s "http://localhost:8080/api/v1/runs/{runId}/logs?status=FAILED&size=100" | jq .
```

### Query Catalog

```bash
# Listar todas las queries
curl -s http://localhost:8080/api/v1/queries | jq .

# Editar una query
curl -s -X PUT http://localhost:8080/api/v1/queries/{id} \
  -H "Content-Type: application/json" \
  -d '{"timeoutSeconds": 60, "displayOrder": 5}' | jq .

# Activar / desactivar una query
curl -s -X DELETE http://localhost:8080/api/v1/queries/{id}/toggle | jq .
```

### Server Registry

```bash
# Listar servidores
curl -s http://localhost:8080/api/v1/servers | jq .

# Editar un servidor
curl -s -X PUT http://localhost:8080/api/v1/servers/{id} \
  -H "Content-Type: application/json" \
  -d '{"host": "192.168.1.11", "port": 1433}' | jq .

# Activar / desactivar servidor
curl -s -X DELETE http://localhost:8080/api/v1/servers/{id}/toggle | jq .

# Forzar recarga de datasources dinámicos
curl -s -X POST http://localhost:8080/api/v1/servers/refresh | jq .
```

### Scheduler

```bash
# Estado del scheduler
curl -s http://localhost:8080/api/v1/scheduler/status | jq .

# Trigger manual inmediato
curl -s -X POST http://localhost:8080/api/v1/scheduler/trigger | jq .

# Cambiar cron expression en caliente (cada 30 minutos)
curl -s -X PUT http://localhost:8080/api/v1/scheduler/cron \
  -H "Content-Type: application/json" \
  -d '{"cron": "0 */30 * * * *"}' | jq .
```

### Actuator

```bash
curl -s http://localhost:8080/actuator/health | jq .
curl -s http://localhost:8080/actuator/metrics | jq .
curl -s http://localhost:8080/actuator/scheduledtasks | jq .
```

---

## Arquitectura de alto nivel

```
┌─────────────────────────────────────────────────┐
│                Q70 (servidor central)            │
│                                                  │
│  ┌──────────────┐    ┌────────────────────────┐  │
│  │ Spring Boot  │    │   SQL Server (Q70)     │  │
│  │ Application  │◄──►│   monitoring_db        │  │
│  │              │    │  ┌─────────────────┐   │  │
│  │  REST API    │    │  │ server_registry │   │  │
│  │  Scheduler   │    │  │ query_catalog   │   │  │
│  │  Orchestrator│    │  │ monitoring_run  │   │  │
│  └──────┬───────┘    │  │ query_result    │   │  │
│         │            │  │ execution_log   │   │  │
│         │HikariCP    │  └─────────────────┘   │  │
└─────────┼────────────└────────────────────────┘  │
          │ (hasta 120 conexiones en paralelo)      │
          │                                         │
    ┌─────┼──────────────────────────────────┐      │
    │     ▼          Servidores remotos       │      │
    │  ┌──────┐  ┌──────┐  ┌──────┐  ┌────┐ │      │
    │  │SQL01 │  │SQL02 │  │ORA01 │  │... │ │      │
    │  └──────┘  └──────┘  └──────┘  └────┘ │      │
    └─────────────────────────────────────────┘      │
```

---

## Notas de seguridad

- Todas las contraseñas de servidores remotos se cifran con **Jasypt PBEWithMD5AndDES** antes de persistirse.
- La clave maestra Jasypt se pasa como variable de entorno `JASYPT_PASSWORD`, nunca en código.
- Los endpoints no tienen autenticación por defecto; se recomienda agregar Spring Security en producción.
