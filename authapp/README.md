# AuthApp API

## Run the application

Start the application with `.\mvnw.cmd spring-boot:run`. The configured PostgreSQL database must be available.

## Swagger UI

Open [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) to explore and call the API. The OpenAPI document is at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

## Endpoints

* `POST /signin` creates an account.
* `POST /login` validates the supplied username and password.
* `GET /users/me?username={username}` returns the matching user's ID and username. The profile response does not include the password.

The profile endpoint currently identifies the user by its `username` query parameter; it does not require a login session or bearer token.

## Run tests

Run all tests with `.\mvnw.cmd test`, or run only the authentication service tests with `.\mvnw.cmd -Dtest=AuthServiceTest test`.
