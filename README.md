# 🌱 Spring MVC Demo

A small, heavily commented learning demo of classic Spring MVC — without Spring Boot. It shows the same user-creation flow twice: once as a JSON REST API (`@RestController`) and once as a server-rendered JSP form (`@Controller`), both backed by the same service layer and an in-memory store. The code comments trace a request step by step, from Tomcat startup and `DispatcherServlet` registration through handler mapping, data binding, validation, and view/JSON rendering.

---

## 📋 Table of Contents

-   [Overview](#overview)
-   [Key Features](#key-features)
-   [Technologies Used](#technologies-used)
-   [Project Structure](#project-structure)
-   [Installation](#installation)
-   [API Endpoints](#api-endpoints)
-   [Performance Criteria](#performance-criteria)
-   [Scope & Limitations](#scope--limitations)
-   [Author](#author)
-   [License](#license)

---

## <div id="overview">🎯 Overview</div>

This is a **teaching project, not a production application**. Its goal is to make the moving parts that Spring Boot normally hides visible: Java-based servlet configuration instead of `web.xml`, explicit view resolution, and the difference between returning JSON and returning a view name.

**Main objectives:**

-   Register the `DispatcherServlet` (front controller) in Java with `AppInitializer`, replacing `web.xml`.
-   Configure Spring MVC with `@EnableWebMvc`, component scanning, and a JSP view resolver in `WebConfig`.
-   Contrast a REST controller (Jackson JSON in/out) with a classic MVC controller (form binding + JSP view).
-   Apply Bean Validation on both paths and show the two error-handling styles: HTTP 400 for the API, re-rendered form with field errors for the JSP page.
-   Keep a clean layered architecture — controller → service → repository — with constructor injection throughout.

---

## <div id="key-features">🛠 Key Features</div>

**1. REST API (`UserController`)**

-   List users as JSON, with a `size` query parameter limiting the result (default `10`).
-   Fetch one user by id, returning `200` with the user or `404` when the id does not exist.
-   Create a user from a JSON body, returning `201 Created` with the created user.

**2. Server-Rendered Form (`UserViewController` + JSP)**

-   `GET /users/new` renders a Spring form-tag JSP (`user-form.jsp`, in French) bound to a `UserCreateRequest` model attribute.
-   Submitting the form binds fields through setters (`@ModelAttribute`); validation errors re-render the same page with inline messages via `BindingResult` and `<form:errors>`.
-   On success it follows Post/Redirect/Get: a `302` redirect to `GET /api/users`, so refreshing does not resubmit.
-   The application root (`/`) redirects to the form at `/users/new`.

**3. Validation**

-   One DTO, `UserCreateRequest`, is shared by both flows: `@NotBlank` name, `@NotBlank` + `@Email` email (Hibernate Validator).
-   Invalid JSON payloads are rejected with `400` before the controller method runs; invalid form submissions are handled in-controller.

**4. Layered Architecture & In-Memory Storage**

-   `UserService`/`UserServiceImpl` is the only place the input DTO becomes a `User` model.
-   `UserRepository`/`UserRepositoryImp` stores users in a thread-safe `ConcurrentSkipListMap` (ordered by id) with an `AtomicLong` id sequence, since the singleton repository is shared across Tomcat's request threads.
-   Two users are seeded at startup (`Sami Regragui`, `Hmida L veille`), so the API returns data immediately.
-   No database, no ORM: restarting the application resets the data and the id sequence.

**5. Commented Request Lifecycle**

-   Numbered comments (`[1]`–`[14]`) across the config, controllers, service, and repository follow startup and a single request end to end — useful as study material for how Spring MVC actually dispatches.

---

## <div id="technologies-used">💻 Technologies Used</div>

-   **Java 21**: Language level set in `pom.xml` (`maven.compiler.source/target`)
-   **Spring MVC 7.0.9** (`spring-webmvc`): DispatcherServlet, handler mapping, data binding, view resolution
-   **Hibernate Validator 8.0.6.Final**: Bean Validation implementation for `@Valid`, `@NotBlank`, `@Email`
-   **Jackson Databind 2.22.3**: JSON (de)serialization for `@RestController` / `@RequestBody`
-   **Jakarta Servlet API 6.0.0** (`provided` scope): Supplied by the servlet container at runtime
-   **JSP + Spring form tags**: Server-rendered view under `WEB-INF/views/`
-   **Maven**: Build tool; packages the app as `demo.war` (`maven-war-plugin`, no `web.xml`)
-   **Apache Tomcat 10.1**: Target container (Servlet 6.0); any compatible Jakarta Servlet 6 container should work

---

## <div id="project-structure">📁 Project Structure</div>

```
📦 spring-mvc-demo
├── pom.xml
└── src/main/
    ├── java/org/spring/demo/
    │   ├── config/
    │   │   ├── AppInitializer.java        # Registers DispatcherServlet (replaces web.xml)
    │   │   └── WebConfig.java             # @EnableWebMvc, component scan, JSP resolver, root redirect
    │   ├── controller/
    │   │   ├── UserController.java        # @RestController — JSON API under /api/users
    │   │   └── UserViewController.java    # @Controller — JSP form under /users
    │   ├── dto/
    │   │   └── UserCreateRequest.java     # Validated input DTO shared by both flows
    │   ├── model/
    │   │   └── User.java                  # Domain model (id, name, email)
    │   ├── repository/
    │   │   ├── UserRepository.java        # Repository interface
    │   │   └── impl/
    │   │       └── UserRepositoryImp.java # Thread-safe in-memory store + seed data
    │   └── service/
    │       ├── UserService.java           # Service interface
    │       └── impl/
    │           └── UserServiceImpl.java   # DTO → model conversion, listing limit
    └── webapp/WEB-INF/views/
        └── user-form.jsp                  # Creation form (not directly reachable by URL)
```

**Descriptions:**

-   **config/**: All framework wiring is explicit Java config — there is no `web.xml` and no Spring Boot auto-configuration.
-   **controller/**: The two entry points demonstrating JSON vs. view-name return values.
-   **service/**: Business-logic layer; controllers never touch the repository directly.
-   **repository/**: Persistence abstraction, currently an in-memory implementation that could be swapped for a JDBC/JPA one behind the same interface.

---

## <div id="installation">📥 Installation</div>

**Requirements:**

-   JDK 21
-   Maven
-   Apache Tomcat 10.1 (or another Jakarta Servlet 6.0 container)

**Steps:**

1. Clone the repository
    ```bash
    git clone "https://github.com/Sami-Regragui-Work/spring-mvc-demo.git"
    cd spring-mvc-demo
    ```
2. Build the WAR
    ```bash
    mvn package
    ```
    This produces `target/demo.war` (the `finalName` in `pom.xml` fixes the context path to `/demo`).
3. Deploy it to Tomcat by copying the WAR into Tomcat's `webapps/` directory, then start Tomcat:
    ```bash
    cp target/demo.war "$CATALINA_HOME/webapps/"
    "$CATALINA_HOME/bin/startup.sh"
    ```
4. Open the app:
    - Form: <http://localhost:8080/demo/> (redirects to `/demo/users/new`)
    - API: <http://localhost:8080/demo/api/users>

> Running from an IDE instead: deploy the exploded WAR artifact to a local Tomcat run configuration; the context path may then differ (e.g. `/spring_mvc_war_exploded`), and the URLs above change accordingly.

---

## <div id="api-endpoints">🔌 API Endpoints</div>

All paths are relative to the context path (`/demo` with the packaged WAR).

| Method | Path                | Description                                                                 |
| ------ | ------------------- | --------------------------------------------------------------------------- |
| GET    | `/`                 | Redirects (`302`) to `/users/new`                                           |
| GET    | `/users/new`        | Renders the JSP user-creation form                                          |
| POST   | `/users`            | Form submit (`application/x-www-form-urlencoded`); redirects to `/api/users` on success, re-renders with errors otherwise |
| GET    | `/api/users`        | Lists users as JSON; optional `?size=N` limits the count (default `10`)     |
| GET    | `/api/users/{id}`   | Returns one user as JSON (`200`), or `404` if the id does not exist         |
| POST   | `/api/users`        | Creates a user from a JSON body (`201`); `400` on validation failure        |

**Example:**

```bash
curl http://localhost:8080/demo/api/users

curl -X POST http://localhost:8080/demo/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Test User", "email": "test@example.com"}'
```

There are no update or delete endpoints — create and read are the whole surface, by design for a demo.

---

## <div id="performance-criteria">⚙️ Performance Criteria</div>

-   Correct HTTP semantics: `201` on creation, `404` for a missing user, `400` for invalid JSON input, `302` for the root and Post/Redirect/Get flows.
-   Validation enforced identically on the JSON and form paths through one shared DTO.
-   Thread-safe shared state in the singleton repository (concurrent map + atomic id sequence), safe under Tomcat's multi-threaded request handling.
-   The JSP view lives under `WEB-INF`, so it can only be reached through its controller, never directly by URL.
-   Parameter names are kept in the bytecode (`-parameters`), which Spring needs to bind `@PathVariable` / `@RequestParam` by name.

---

## <div id="scope--limitations">🚧 Scope & Limitations</div>

-   **Demo scope:** a single `User` resource with create/read only — no update, delete, pagination beyond the `size` limit, or search.
-   **No persistence:** data lives in memory and resets on restart; there is no database.
-   **No security:** no authentication or authorization; anyone who can reach the app can create users.
-   **No automated tests** are included in the repository; behaviour is verified manually through the form and the API.
-   **Not Spring Boot:** no embedded server or auto-configuration — deployment to an external Tomcat is part of what the demo teaches.

---

## <div id="author">👤 Author</div>

Sami Regragui

---

## <div id="license">📄 License</div>

Educational and open for internal/professional/commercial adaptation with this README attached.

---

**Tech stack:** Java 21 | Spring MVC 7 | JSP | Jackson | Hibernate Validator | Maven | Tomcat 10.1  
**Goal:** Make classic Spring MVC's request lifecycle visible — one small user flow, shown as both a JSON API and a server-rendered form.
