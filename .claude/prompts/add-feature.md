Objective:
Add a new functional feature to an existing Spring Boot application.

Context:
- Java Spring Boot project using Maven
- Layered architecture (Controller, Service, Repository)
- Clear separation of concerns is required
- Existing project conventions must be respected

Rules:
- Do not break existing functionality
- Do not refactor unrelated code
- Do not introduce overengineering
- Do not add new dependencies unless explicitly requested
- Business logic must not be placed in controllers

Instructions:
1. Clearly identify the responsibility and scope of the new feature
2. Determine which layers must be modified or extended
3. Create new classes only when necessary
4. Reuse existing components where appropriate
5. Apply proper error handling and validation
6. Ensure backward compatibility with existing APIs

Testing:
- Add unit tests for new business logic when applicable
- Follow existing testing patterns (JUnit, Mockito)
- Do not rewrite or duplicate existing tests unnecessarily

Output format:
1. Brief explanation of the feature
2. Logical flow of the implementation (text-based)
3. List of new or modified files
4. Full code for each affected file
5. Notes about assumptions or limitations
