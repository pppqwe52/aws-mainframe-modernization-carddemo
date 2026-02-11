# Technology Stack

## Backend (4_transform_code/backend/)
- **Language**: Java 17 LTS
- **Framework**: Spring Boot 3.2.x
- **Security**: Spring Security 6 + JWT (jjwt 0.12.3)
- **Database**: PostgreSQL 15 with Spring Data JPA
- **Migrations**: Flyway
- **Build**: Maven 3.9+
- **API Docs**: SpringDoc OpenAPI 2.3.0
- **Monitoring**: Micrometer + Prometheus
- **Testing**: JUnit 5, Testcontainers, JaCoCo

## Frontend (4_transform_code/frontend/)
- **Framework**: Vue 3.4 with Composition API
- **Language**: TypeScript 5.x
- **Build**: Vite 5.x
- **UI Library**: Element Plus 2.5
- **Styling**: Tailwind CSS 3.4
- **State**: Pinia 2.1
- **Routing**: Vue Router 4.2
- **HTTP**: Axios 1.6
- **Validation**: Vee-Validate + Zod
- **Testing**: Vitest

## Infrastructure
- **Containers**: Docker, Docker Compose
- **Cloud**: AWS ECS Fargate, RDS, ALB, ECR
- **IaC**: CloudFormation templates in `4_transform_code/aws/`

## Common Commands

### Backend
```bash
cd 4_transform_code/backend
mvn clean install          # Build
mvn test                   # Run tests
mvn spring-boot:run        # Start dev server
mvn spring-boot:run -Dspring-boot.run.profiles=dev  # With profile
```

### Frontend
```bash
cd 4_transform_code/frontend
npm install                # Install dependencies
npm run dev                # Start dev server
npm run build              # Production build
npm run test               # Run tests
npm run lint               # Lint code
npm run type-check         # TypeScript check
```

### Docker
```bash
cd 4_transform_code
docker-compose up -d                              # Start all services
docker-compose -f docker-compose.dev.yml up -d    # Dev mode
docker-compose logs -f backend                    # View logs
```

## API Endpoints
- Backend API: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- Health: `http://localhost:8080/api/actuator/health`
- Frontend: `http://localhost:3000` (dev) or `http://localhost` (docker)
