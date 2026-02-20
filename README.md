# 🚗 Drivz – Microservices Ride Booking Backend

Drivz is a scalable ride-booking backend system built using Spring Boot and a microservices architecture.  
The system is designed to simulate real-world ride-hailing platforms with service discovery, API gateway routing, authentication, and inter-service communication.

---

## 🏗 Architecture Overview

Drivz follows a **Microservices Architecture** with:

- API Gateway
- Service Registry (Eureka)
- Authentication Service
- Booking Service
- Location Service
- Review Service
- Socket Server
- Common Shared Library

All services are independently deployable and communicate via REST APIs.

---

## 🛠 Tech Stack

- Java 17
- Spring Boot
- Spring Cloud
- Spring Security
- Eureka Server
- API Gateway
- Gradle (Multi-module)
- REST APIs
- WebSockets (Socket Server)

---

## 📦 Services Breakdown

### 1️⃣ Drivz-ApiGateway
- Central entry point
- Routes client requests to respective services
- Load balancing & request filtering

### 2️⃣ Drivz-ServiceRegistry
- Eureka server
- Handles service discovery

### 3️⃣ Drivz-AuthService
- User authentication & authorization
- Secure login system

### 4️⃣ Drivz-BookingService
- Ride creation
- Ride status management
- Booking lifecycle

### 5️⃣ Drivz-LocationService
- Manages driver & passenger location data
- Real-time location updates

### 6️⃣ Drivz-ReviewService
- Passenger & driver rating system
- Ride feedback management

### 7️⃣ Drivz-SocketServer
- WebSocket-based real-time communication
- Live ride updates

### 8️⃣ Drivz-CommonLibrary
- Shared DTOs and utilities across services

---

## 🔁 Service Communication Flow

Client → API Gateway → Service → Database  
Services register themselves with Eureka for dynamic discovery.

---
