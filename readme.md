Infrastructure services:

1 - config server to get configs in other servers.
2 - Eureka discovery server.
3 - Gate-way server.

Business services:
4 - User service
5 - Product service
6 - Order service
7 - Inventory service

Centralized authentication
Auth Service	A standalone service (e.g. auth-service) that handles JWT creation and validation.
JWT Tokens	Issued by Auth Service on login; verified by Gateway filter for each request.
Gateway Filter	Validates JWT before routing to other services (like a global security guard).
Role-based Access	Use @PreAuthorize("hasRole('ADMIN')") etc. inside services, after JWT validation.


next step
add messaging

