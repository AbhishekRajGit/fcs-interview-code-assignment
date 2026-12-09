# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
I would gradually move the database access code toward a consistent Repository pattern, while keeping business rules in the domain/use-case or service layer. The current code base uses different styles, such as Active Record/Panache, repositories, and direct EntityManager access. Each can work, but mixing them makes the application harder to understand, test, and maintain because persistence logic is spread across different places.

A repository provides a clear boundary between the domain/application logic and the database. It also makes queries easier to centralize and allows use cases to be tested with mocks or alternative implementations. I would avoid a large rewrite: first identify duplicated or complex persistence logic, introduce repositories around those areas, and migrate incrementally. For simple CRUD operations, Panache can remain useful if the team applies it consistently. I would choose the approach that best fits the existing Quarkus architecture rather than refactor purely for uniformity.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
OpenAPI-first is useful when an API contract needs to be explicit and agreed upon before implementation. It provides a machine-readable specification, supports client/server code generation, improves documentation, and helps keep API behaviour consistent across teams. Its disadvantages are that generated code can be less flexible, generation adds a build step, and developers must update the YAML specification rather than manually editing generated files.

Code-first is usually quicker and more natural for smaller or internal APIs. Developers can use the framework directly and make implementation changes easily. However, documentation and implementation can drift apart, and API contracts may be less visible to consumers unless they are maintained carefully.

For this project, I would prefer a consistent contract-first approach for public or externally consumed APIs such as Warehouse, especially when multiple teams or clients depend on them. For smaller internal endpoints, code-first is reasonable if the API documentation is generated and validated. Most importantly, I would standardize the chosen approach per API boundary and avoid manually changing generated source code; changes should be made in the OpenAPI specification and regenerated.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would prioritize tests by business risk and by how likely a defect is to cause data loss, invalid state, or a broken API contract. First, I would cover domain and use-case logic with unit tests: warehouse creation, replacement, archiving, capacity/stock validation, unique business unit codes, location validation, and store/product rules. These tests are fast and should cover both successful paths and important boundary and failure cases.

Next, I would add integration tests for repository and database behaviour, including persistence, queries, transaction boundaries, and rollback behaviour. API tests should verify request validation, response status codes and payloads, not-found cases, and the OpenAPI contract. For integrations such as the legacy store gateway, I would test that external side effects happen only after a successful database commit, including a rollback scenario.

I would run the full test suite in CI for every pull request, keep tests deterministic, and use test data that is isolated between tests. Coverage reports (for example, JaCoCo) can highlight untested code, but I would not target a percentage alone. I would review coverage of critical business rules and branches, add regression tests for every production bug, and periodically remove flaky or redundant tests. This keeps the suite useful while controlling execution time and maintenance cost.
```