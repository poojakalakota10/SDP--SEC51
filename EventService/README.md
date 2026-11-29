# EventService - StageFront Review 1

Based on the UserService, ProductService, OrderService and EurekaServer code supplied for the SOA/SDP class.

## Review 1 coverage

- CRUD operations for Event
- Eureka Client configuration
- OpenFeign service-to-service communication
- Swagger/OpenAPI
- PostgreSQL + JPA
- Validation
- Exception handling
- Actuator

## JWT

JWT/SecurityConfig/JwtUtil/JwtFilter are intentionally kept only in UserService, following the class requirement.

EventService does not implement JWT. For the service-to-service demo, EventService forwards the incoming Authorization header to UserService through Feign.

## Service-to-service demo

GET /event/user/{id}

Flow:

EventService -> UserService /user/display/{id}

Start EurekaServer first, then UserService, then EventService.

## Event CRUD endpoints

GET    /event/
GET    /event/instance
POST   /event/add
GET    /event/displayall
GET    /event/display/{id}
PUT    /event/update/{id}
DELETE /event/delete/{id}
