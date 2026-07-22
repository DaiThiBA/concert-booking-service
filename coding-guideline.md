# Coding Guideline

## Package structure
- `com.geekup.concertbooking.entity`: JPA entities.
- `com.geekup.concertbooking.repository`: Spring Data repositories.
- `com.geekup.concertbooking.service`: business logic.
- `com.geekup.concertbooking.controller`: REST controllers.
- `com.geekup.concertbooking.config`: configuration classes.
- `com.geekup.concertbooking.dto`: request/response payloads.

## Entity conventions
- Use `@Entity` and `@Table(name = "...")`.
- Use Lombok to eliminate boilerplate:
  - `@Getter`
  - `@Setter`
  - `@NoArgsConstructor`
  - `@AllArgsConstructor`
- Keep entity fields private and map with `@Column` / `@JoinColumn`.
- Use `@PrePersist` / `@PreUpdate` for audit timestamps.
- Keep entities as data models; avoid business logic inside them.

## Database and migration
- Use Flyway migrations under `src/main/resources/db/migration`.
- Keep `spring.jpa.hibernate.ddl-auto=none` for production-like behavior.
- Configure local database in `src/main/resources/application.properties`.

## Code style
- Use camelCase for fields and methods.
- Use clear method names.
- Keep controllers thin and delegate to services.
- Use DTO + `@Valid` for request validation.
- Write tests for repositories, service logic, and controllers.

## Lombok usage
- Keep Lombok annotations for boilerplate only.
- Do not replace explicit logic methods with Lombok-generated code.
- Keep entity classes clean and concise.

## Commit conventions
- One feature/fix per commit.
- Use short, meaningful commit messages.
- Keep code review comments focused on behavior and structure.
