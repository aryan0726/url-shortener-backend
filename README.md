# URL Shortener Backend

## Run Locally

1. Start database, redis, kafka: `docker-compose up -d`
2. Run the app: `./mvnw spring-boot:run`
3. Swagger UI: http://localhost:8080/swagger-ui.html

## API Endpoints

- `POST /api/auth/signup` - register
- `POST /api/auth/login` - login (returns JWT)
- `POST /api/urls/shorten` (Bearer token) - create short URL
- `GET /{shortCode}` - redirect
- `GET /api/analytics/url/{shortCode}` - get statistics
- `GET /api/admin/users` (ADMIN) - list users

All endpoints are documented in Swagger.
