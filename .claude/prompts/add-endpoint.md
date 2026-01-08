Objective:
Add a new REST endpoint to an existing Spring Boot application.

Context:
- Java Spring Boot project using Maven
- Layered architecture (Controller → Service → Repository)
- DTOs are preferred for request and response bodies
- Standard HTTP status codes must be used

Rules:
- Do not place business logic in controllers
- Do not break existing endpoints
- Do not refactor unrelated code
- Do not add new dependencies unless explicitly requested

Instructions:
1. Define the endpoint path, HTTP method, and responsibility
2. Create or update DTOs if needed
3. Implement the business logic in the service layer
4. Access persistence only through repositories (if required)
5. Handle errors using appropriate HTTP responses
6. Follow existing naming and package conventions

Testing:
- Add unit tests for the service layer if applicable
- Add controller tests only when meaningful
- Do not duplicate existing test patterns

Output format:
1. Short explanation of the endpoint
2. Endpoint definition (method + path)
3. List of modified or new files
4. Full code for each affected file
