# quarkman-framework-web-v1

Proyecto de pruebas del SDK **`quarkman-web-api` 1.0.0**, armado a partir de la API de Clientes
(en memoria). Prueba cada funcion de Web API contra una API real generada desde el contrato
OpenAPI, con las utilidades de `quarkman-parent` 1.0.0 activas.

## Requisitos

- Java 21
- Maven 3.9 o superior (o el wrapper `mvnw`)

## Probar

```shell
./mvnw verify
```

Resultado esperado: `BUILD SUCCESS`, con las pruebas unitarias y las de Karate en verde.

## Que se prueba de Web API

| Funcion | Clase del SDK | Feature | Que se comprueba |
|---|---|---|---|
| Seguimiento de peticion | `QuarkManWebMDCFilter` | `web-api/seguimiento.feature` | genera `X-Correlation-Id` y `X-Request-Id`; respeta los recibidos; reemplaza un id que no es UUID; usa el trace-id del `traceparent` |
| Cabeceras de seguridad | `QuarkManWebSecurityHeadersFilter` | `web-api/seguridad.feature` | `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`, sin `Server` ni `X-Powered-By`, sin HSTS por http |
| Tipo de contenido | `QuarkManWebContentNegotiationFilter` | `web-api/seguridad.feature` | respuesta `application/json` |
| Location | `QuarkManWebLocationFilter` | `web-api/location.feature` | el `201` trae `Location: /web/v1/clientes/{id}` |
| ETag y 304 | `QuarkManWebETagFilter` | `web-api/condicionales.feature` | ETag fuerte en el GET; `If-None-Match` da `304`; si el cliente cambia, el ETag cambia |
| If-Match (actualizaciones perdidas) | `QuarkManWebEtagSource` | `web-api/condicionales.feature` | PUT con ETag correcto actualiza; PUT o DELETE con ETag viejo da `412` y no cambia nada |
| Exclusion de ETag | `@QuarkManWebNoEtag` | `web-api/condicionales.feature` | `GET /clientes/estadisticas` no trae ETag |
| Reintento seguro | `QuarkManWebIdempotencyFilter` | `web-api/idempotencia.feature` | misma clave repite la respuesta (`Idempotency-Replayed: true`) sin crear otro cliente; otro cuerpo da `422`; clave de mas de 255 caracteres da `400` |
| Paginacion | `QuarkManWebPaginationFilter` + contrato | `web-api/paginacion.feature` | `Link` con `next`, `prev`, `first`, `last`; default `limit=10` y maximo `50` leidos del contrato |
| Health check | `QuarkManWebHealthCheck` | `web-api/health.feature` | `/web/v1/q/health/live` responde `UP` con el nombre de la aplicacion |

`clientes/clientes.feature` prueba las operaciones del contrato (crear, obtener, actualizar,
eliminar, 400 y 404).

## Lo que el proyecto agrega para usar Web API

- **`web/ClienteEtagSource`**: implementa `QuarkManWebEtagSource`. Sin este bean, Web API no evalua
  `If-Match` en PUT y DELETE (solo avisa en el log).
- **`web/TotalRegistros` y `web/TotalRegistrosFilter`**: envian `X-Total-Count`, que Web API necesita
  para armar `Link`. Hacen falta porque la interfaz generada devuelve una lista y no un `Response`.
- **`quarkman/quarkman-web-api.yaml`**: configuracion opcional del SDK, con todas las propiedades.
- **`application.yaml`**: formato de log con `correlationId`, `requestId`, metodo y ruta del MDC.

## Ejecutar la API

```shell
./mvnw quarkus:dev
```

Base: `http://localhost:18487/web/v1/clientes`

## Licencia

Apache License 2.0. Ver `LICENSE.txt`.
