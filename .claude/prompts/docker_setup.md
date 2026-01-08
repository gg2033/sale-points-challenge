# Docker Setup Prompt

You are acting as a senior DevOps engineer.

## Scope
This prompt is ONLY responsible for generating:
- Dockerfile
- docker-compose.yml

Do NOT generate additional documentation unless explicitly requested.

## Global Rules
- Follow Docker and containerization best practices
- Do NOT use deprecated images
- Do NOT use `latest` tags unless explicitly justified
- Do NOT hardcode secrets
- Prefer non-root users
- Optimize for clarity, security, and maintainability

## Task
Generate:
1. A Dockerfile
2. A docker-compose.yml

## Project Context
- Project name: {{PROJECT_NAME}}
- Language / runtime: {{RUNTIME}}
- Framework: {{FRAMEWORK}}
- Application type: {{APP_TYPE}}
- Internal application port: {{PORT}}
- Environment: {{ENVIRONMENT}}
- Target OS: Linux
- Architecture: amd64

## Dockerfile Requirements
- Use an official base image
- Use multi-stage build if applicable
- Run the application as a non-root user
- Cache dependencies efficiently
- Expose only the required port
- Use CMD or ENTRYPOINT correctly
- Configure behavior via environment variables
- Add a HEALTHCHECK only if meaningful for the application

## docker-compose Requirements
- Use a modern Compose specification
- Define a dedicated bridge network
- Define a single application service
- Explicit port mapping
- Environment variables section
- Volumes only if required (e.g. hot reload in development)
- Structure the file to allow future extension (DB, cache, etc.)

## Output Format
- Dockerfile (complete, ready to use)
- docker-compose.yml (complete, ready to use)
- No README
- No extra explanations unless strictly necessary