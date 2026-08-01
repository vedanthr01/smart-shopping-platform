# 🛒 Smart Shopping Platform — Microservices Architecture

A production-grade **Microservices-based E-Commerce Platform**
built with Spring Boot, Spring Cloud, React, Docker, and more.

## 🏗️ Architecture
![alt text](image.png)

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java, Spring Boot 3.5/4.1 |
| Microservices | Spring Cloud, Eureka, OpenFeign |
| Gateway | Spring Cloud Gateway (WebFlux) |
| Security | Spring Security + JWT |
| ORM | Hibernate / Spring Data JPA |
| Databases | MySQL 8.0 (per service) |
| Caching | Redis |
| Frontend | React, React Router, Axios |
| DevOps | Docker, Docker Compose |
| Tools | Maven, Git, Postman |

## 📦 Microservices

| Service | Port | Description |
|---|---|---|
| Eureka Server | 8761 | Service Registry |
| Config Server | 8888 | Centralized Config |
| API Gateway | 8080 | Single Entry Point |
| User Service | 8081 | Auth + JWT |
| Product Service | 8082 | Products + Redis Cache |
| Order Service | 8083 | Orders + OpenFeign |
| Payment Service | 8084 | Payments + @Transactional |

## 🚀 How to Run

### Option 1 — Docker Compose (Recommended)
```bash
git clone https://github.com/vedanthr01/smart-shopping-platform
cd smart-shopping-platform
docker-compose up --build
```
Open: http://localhost:3000

### Option 2 — Manual (Development)
1. Start MySQL and Redis
2. Run each service in IntelliJ
3. Start React: `cd frontend && npm start`

## 🔑 Default Credentials
![alt text](image-1.png)


## 🎯 Key Features
- ✅ JWT Authentication across all services
- ✅ Service Discovery with Eureka
- ✅ API Gateway with centralized routing
- ✅ Redis caching for products
- ✅ OpenFeign for inter-service calls
- ✅ @Transactional payment processing
- ✅ Role-based access (Admin/Customer)
- ✅ Pagination, Search, Filter
- ✅ Docker containerization

## 👨‍💻 Developer
**Vedanth R** — Java Full Stack Developer
- GitHub: [vedanthr01](https://github.com/vedanthr01)
- LinkedIn: [Vedanth R](https://linkedin.com/in/vedanth-r-15734937a)