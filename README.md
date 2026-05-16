# polizas-api

API de Gestión de Pólizas (Spring Boot) — Prueba técnica Módulo 2.

## Requisitos

- Java 17+
- Maven 3.9+

## Ejecución

```bash
mvn spring-boot:run
```

La API queda en `http://localhost:8080`.

Consola H2: `http://localhost:8080/h2-console` (JDBC: `jdbc:h2:mem:polizasdb`, usuario `sa`, sin contraseña).

## Seguridad

Todas las peticiones requieren el header:

```
x-api-key: 123456
```

## Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/v1/polizas?tipo=&estado=` | Listar pólizas |
| GET | `/api/v1/polizas/{id}/riesgos` | Riesgos de una póliza |
| POST | `/api/v1/polizas/{id}/renovar` | Renovar con IPC (`{"ipc": 5}`) |
| POST | `/api/v1/polizas/{id}/cancelar` | Cancelar póliza y riesgos |
| POST | `/api/v1/polizas/{id}/riesgos` | Agregar riesgo (solo COLECTIVA) |
| POST | `/api/v1/riesgos/{id}/cancelar` | Cancelar un riesgo |
| POST | `/core-mock/evento` | Mock CORE (`{"evento":"ACTUALIZACION","polizaId":"..."}`) |

## Datos de prueba (data.sql)

| ID póliza | Tipo | Estado |
|-----------|------|--------|
| `a1111111-1111-1111-1111-111111111111` | INDIVIDUAL | ACTIVA |
| `b2222222-2222-2222-2222-222222222222` | COLECTIVA | ACTIVA |
| `c3333333-3333-3333-3333-333333333333` | COLECTIVA | CANCELADA |

## Ejemplos curl

```bash
# Listar pólizas activas individuales
curl -H "x-api-key: 123456" "http://localhost:8080/api/v1/polizas?tipo=INDIVIDUAL&estado=ACTIVA"

# Renovar póliza colectiva con IPC 4.5%
curl -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" \
  -d "{\"ipc\": 4.5}" \
  http://localhost:8080/api/v1/polizas/b2222222-2222-2222-2222-222222222222/renovar

# Agregar riesgo a colectiva
curl -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" \
  -d "{\"descripcion\": \"Apartamento 1204\"}" \
  http://localhost:8080/api/v1/polizas/b2222222-2222-2222-2222-222222222222/riesgos
```

## Tests

```bash
mvn test
```

## Repositorio

https://github.com/Lmrg000/polizas-api
