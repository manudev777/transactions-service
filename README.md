# 🏦 Transactions Service

Microservicio **Transactions Service** de la plataforma **BankX**, encargado de procesar y validar transacciones financieras con control de riesgo y soporte reactivo mediante **Spring WebFlux**.

---

## 🚀 Tecnologías principales

- **Java 17**
- **Spring Boot 3.5.x**
- **Spring WebFlux**
- **Reactive MongoDB**
- **H2 Database** (para reglas de riesgo)
- **Resilience4j Circuit Breaker**
- **Reactor Context / MDC Logging**
- **Server-Sent Events (SSE)** para streaming de transacciones
- **Docker / Docker Compose**

---

## ⚙️ Configuración del entorno

### 1️⃣ Variables principales (`application.yml`)

```yaml
server:
  port: 8084

spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/bankx
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: false
  h2:
    console:
      enabled: true
      path: /h2

resilience4j:
  circuitbreaker:
    instances:
      riskServiceCB:
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        failureRateThreshold: 50
        waitDurationInOpenState: 5s
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
logging:
  level:
    root: INFO
    com.bankx.transactions: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %replace([traceId=%X{traceId}]){'\\[traceId=\\]', ''} %msg%n"

```

---

## 🐳 Levantar entorno con Docker

### 1️⃣ Requisitos previos
- Tener [Docker](https://docs.docker.com/get-docker/) y [Docker Compose](https://docs.docker.com/compose/install/) instalados.

### 2️⃣ Levantar MongoDB

```bash 
  docker-compose up -d
```

📌 Servicios disponibles:
- **MongoDB:** `localhost:27017`

### 3️⃣ Verificar contenedores

```bash
  docker ps
```

Deberías ver:
```
mongo-bankx
```

### 4️⃣ Detener el entorno

```bash
  docker-compose down
```

---

## 🧪 Ejecución de tests

El proyecto incluye tests unitarios y de integración, por ejemplo:
- `RiskServiceFallbackTest`: prueba del fallback del circuito.
- Validaciones de dominio y trazabilidad reactiva.

Ejecuta los tests con:

```bash 
  mvn clean test
```

---

## ▶️ Ejecución de la aplicación

```bash
  mvn spring-boot:run
```

El servicio estará disponible en:  
👉 [http://localhost:8084](http://localhost:8084)

---

## 🌐 Endpoints principales

| Método | Endpoint | Descripción |
|--------|-----------|-------------|
| `POST` | `/api/transactions` | Crea una transacción |
| `GET` | `/api/transactions?accountNumber=001-0001` | Lista transacciones por cuenta |
| `GET` | `/api/stream/transactions` | Stream reactivo SSE de transacciones |

---

## 📊 Ejemplo de payload

### **Crear transacción**

```json
{
  "accountNumber": "001-0001",
  "type": "DEBIT",
  "amount": 300
}
```

---

## 🧠 Observaciones técnicas

- **MongoDB** almacena las cuentas y transacciones (reactivo).
- **H2** mantiene las reglas de riesgo (bloqueante).
- Se usa **Resilience4j Circuit Breaker** para tolerancia a fallos.
- **MDC + Reactor Context** propaga `traceId` a través de flujos reactivos.
- Logs trazables en formato:
  ```
  2025-10-18 02:33:55 [boundedElastic-1] INFO  c.b.t.service.TransactionService - [traceId=e985742c-5015-43db-889f-e923eae00252] Validando transacción 001-0001 DEBIT 500
  ```

---

## 📂 Estructura del proyecto

```
com.bankx.transactions
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── service
├── util
└── TransactionsServiceApplication.java
```

---

## 🧰 Autor

**Percy Emanuel Pinaud Ramirez — Java Backend Developer**  
Arquitectura reactiva, resiliencia y trazabilidad con Spring WebFlux.
