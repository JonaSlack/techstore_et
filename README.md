# TechStore API - Evaluación 3 AWS Academy

## Arquitectura solicitada
Cliente Postman -> API Gateway -> Application Load Balancer -> ECS Fargate -> techstore-api -> PostgreSQL/RDS -> SQS -> Lambda -> CloudWatch Logs.

## Variables de entorno requeridas en ECS
- `SPRING_DATASOURCE_URL`: URL JDBC de PostgreSQL/RDS.
- `SPRING_DATASOURCE_USERNAME`: usuario de base de datos.
- `SPRING_DATASOURCE_PASSWORD`: contraseña de base de datos.
- `AWS_REGION`: región del Learner Lab, por ejemplo `us-east-1`.
- `AWS_SQS_AUDIT_QUEUE_URL`: URL real de la cola `techstore-audit-queue`.

## Endpoints principales
1. Login:
   - `POST /auth/login`
   - Body:
```json
{
  "username": "admin@techstore.cl",
  "password": "Admin1234"
}
```

2. Crear producto:
   - `POST /api/productos`
   - Header: `Authorization: Bearer <JWT_TOKEN>`

3. Listar productos:
   - `GET /api/productos`
   - Header: `Authorization: Bearer <JWT_TOKEN>`

4. Buscar producto:
   - `GET /api/productos/{id}`
   - Header: `Authorization: Bearer <JWT_TOKEN>`

5. Modificar producto:
   - `PUT /api/productos/{id}`
   - Header: `Authorization: Bearer <JWT_TOKEN>`

6. Eliminación lógica:
   - `DELETE /api/productos/{id}`
   - Header: `Authorization: Bearer <JWT_TOKEN>`

## Auditoría SQS
Cada operación de escritura envía un JSON a SQS:
```json
{
  "accion": "CREAR / MODIFICAR / ELIMINAR",
  "productoId": 1,
  "nombre": "Notebook Lenovo",
  "usuario": "admin@techstore.cl",
  "fecha": "2026-07-07T15:00:00Z"
}
```

## Docker
El Dockerfile usa compilación multi-stage:
- Etapa 1: Maven + Temurin 21 para construir el `.jar`.
- Etapa 2: JRE Alpine liviano para ejecutar.
- Expone el puerto `8080`.
- Ejecuta con usuario seguro `nobody`, no como root.

## ECS Fargate
La Task Definition debe usar:
- CPU: `0.25 vCPU`.
- Memoria: `0.5 GB`.
- Task Role: `LabRole`.
- Task Execution Role: `LabRole`.
- Imagen: `ECR/techstore-api:latest`.
- Puerto del contenedor: `8080`.

## Escalabilidad y monitoreo
ECS Fargate permite ejecutar réplicas del microservicio sin administrar servidores. Si una tarea falla, ECS intenta reiniciarla según el estado deseado del servicio. Con Auto Scaling se pueden aumentar o disminuir réplicas según métricas como uso de CPU o memoria. En comparación con un ambiente local, ECS permite mantener disponibilidad, balanceo de carga con ALB, logs centralizados en CloudWatch y límites claros de CPU/memoria por contenedor.

## GitHub Actions
El pipeline `.github/workflows/deploy.yml` se ejecuta con cada push a `main` y realiza:
1. `mvn clean test`.
2. Build de imagen Docker.
3. Login en Amazon ECR.
4. Push de imagen `latest`.
5. Actualización del servicio ECS Fargate.

Secretos requeridos en GitHub:
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `AWS_SESSION_TOKEN`

## Lambda
El código sugerido para Lambda está en `docs/lambda_function.py`. La función debe llamarse `techstore-audit-logger`, usar runtime Python y asociarse al rol `LabRole`.
