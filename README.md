# entity-service

Spring Boot 3 service with Java 21, Lombok, Spring Web, Hibernate (JPA) and SpringDoc OpenAPI (Swagger).


```bash
mvn spring-boot:run
```


When the app is running: http://localhost:8080/swagger-ui.html


OpenAPI JSON: http://localhost:8080/v3/api-docs


All REST controllers should extend `BaseApiController` so that paths are under `/api/v1/` (e.g. a controller with `@RequestMapping("/users")` is exposed at `/api/v1/users`). Swagger UI is configured with Bearer JWT and documents the tenant/correlation headers (X-Tenant-ID, X-Entity-ID, X-Entity-Type, X-Correlation-ID).
