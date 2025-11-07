# Config Server

A centralized Spring Boot Config Server that provides configuration properties to multiple microservices.

------------------------------------------------------------

### Features
- Centralized management of configuration properties.
- Serves configurations to client services based on application name and profile.
- Provides actuator endpoints for health and info monitoring.

------------------------------------------------------------

### Requirements
- Java 17+
- Maven 3.8+
- Spring Boot 3.x

------------------------------------------------------------

### Running the Server

Using Maven:
mvn spring-boot:run

The server will start on port 8888 by default.

------------------------------------------------------------

### Checking the Server

Once the server is running, check its status using these commands:

Actuator Endpoints:
curl http://localhost:8888/actuator/health
curl http://localhost:8888/actuator/info

Config Server Root:
curl http://localhost:8888/

------------------------------------------------------------

### Getting Configurations

The URL format to request configuration for any service is:

    http://<server-host>:<server-port>/<application-name>/<profile>[/<label>]

Parameters:
- application-name: the name of the client service (e.g., userProfile-service)
- profile: the Spring profile (e.g., default, dev, prod)
- label: optional, branch name in Git (default is main or repository default)

Examples:

Global configuration (all services, default profile):
curl http://localhost:8888/application/default

Service-specific configuration (userProfile-service, default profile):
curl http://localhost:8888/userProfile-service/default

Specific Git branch (develop) for a service:
curl http://localhost:8888/userProfile-service/default/develop

The response is in JSON format containing property sources and key-value pairs.

------------------------------------------------------------

### Configuration Repository



Configurations can be served from:
#### Git repository

    spring:
        cloud:
            config:
                server:
                    git:
                        uri: https://github.com/yourusername/your-config-repo
                        default-label: main  # branch name, usually 'main' or 'master'
                        search-paths: ""     # optional, subfolder inside repo if configs are nested
                        username: your_github_username  # optional for private repo
                        password: your_personal_access_token  # optional for private repo

#### Local filesystem
    spring:
        application:
            name: config-server
        profiles:
            active: native
        cloud:
            config:
                server:
                    native:
                        search-locations: file:../configs
- Other supported backends

Check application.properties (or application.yml) for repository location and credentials.

------------------------------------------------------------

### Notes
- Client services must include the Spring Cloud Config client dependency and point to http://localhost:8888.
- In production, secure the Config Server (e.g., Basic Auth, OAuth2).
- Changes to the repository are available to clients on refresh (/actuator/refresh) if Spring Cloud Bus is configured.

------------------------------------------------------------

Example application.properties

    server.port=8888
    spring.cloud.config.server.git.uri=https://github.com/your-org/config-repo
    spring.cloud.config.server.git.clone-on-start=true

------------------------------------------------------------

### References
- https://spring.io/projects/spring-cloud-config
- https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html
