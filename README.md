# 🌱 Spring MVC Demo

A small, heavily commented learning demo of classic Spring MVC — without Spring Boot. It shows the same user-creation flow twice: once as a JSON REST API (`@RestController`) and once as a server-rendered JSP form (`@Controller`), both backed by the same service layer and an in-memory store. The code comments trace a request step by step, from Tomcat startup and `DispatcherServlet` registration through handler mapping, data binding, validation, and view/JSON rendering.

---

## 📋 Table of Contents

-   [Overview](#overview)
-   [Key Features](#key-features)
-   [Technologies Used](#technologies-used)
-   [Project Structure](#project-structure)
-   [Getting Started (How to Run)](#getting-started)
-   [Configuration](#configuration)
-   [Verification](#verification)
-   [API Endpoints](#api-endpoints)
-   [Testing & CI/CD](#testing)
-   [Troubleshooting & Common Pitfalls](#troubleshooting)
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
-   **Jakarta Servlet API 6.0.0** (`provided` scope, compile-time only — see the container note below): Supplied by the servlet container at runtime, so it is not bundled in the WAR
-   **JSP + Spring form tags**: Server-rendered view under `WEB-INF/views/` (JSP engine supplied by Tomcat)
-   **Maven** (3.9.x recommended; no Maven Wrapper is included): Build tool; packages the app as `demo.war` (`maven-war-plugin` 3.5.1, no `web.xml`)
-   **Apache Tomcat 11.x** (recommended runtime): Spring Framework 7 targets Jakarta EE 11 / Servlet 6.1, which Tomcat 11 provides. Note the mismatch in this repo: `pom.xml` compiles against Servlet API 6.0.0 (the Tomcat 10.1 level) while Spring 7.0.9's baseline is Servlet 6.1 — deploy on Tomcat 11, not 9 (`javax.*`) or 10.1, and treat aligning the `jakarta.servlet-api` version in `pom.xml` to 6.1.0 as a known cleanup item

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

**Architecture / layers** (one `User` entity — `id`, `name`, `email` — plus the `UserCreateRequest` input DTO):

| Layer | Classes | Responsibility |
| ----- | ------- | -------------- |
| Bootstrap / config | `AppInitializer`, `WebConfig` | Register `DispatcherServlet` on `/`, component-scan `org.spring.demo`, JSP view resolver, root redirect |
| Web (REST) | `UserController` | JSON in/out under `/api/users`; status codes `200`/`201`/`400`/`404` |
| Web (MVC view) | `UserViewController`, `user-form.jsp` | Form binding + `BindingResult` errors, Post/Redirect/Get |
| DTO / validation | `UserCreateRequest` | `@NotBlank` name, `@NotBlank` + `@Email` email — shared by both flows |
| Service | `UserService` / `UserServiceImpl` | DTO → `User` conversion, list-size limit; constructor injection |
| Repository | `UserRepository` / `UserRepositoryImp` | Thread-safe in-memory store (`ConcurrentSkipListMap` + `AtomicLong`), seed data |

Request flow: Tomcat → `DispatcherServlet` → handler mapping → controller → service → repository → Jackson JSON (REST) or JSP rendering (form).

---

## <div id="getting-started">🚀 Getting Started (How to Run)</div>

There is **nothing to pre-configure**: no database to create, no `.env` file, no environment variables, no accounts or passwords. The only setup is installing the prerequisites, building the WAR, and deploying it to Tomcat. Data is seeded in memory at startup (two demo users, ids `1` and `2`) and resets on every restart.

### Prerequisites

| Tool | Version | Why / notes |
| ---- | ------- | ----------- |
| JDK | **21** (or newer) | `pom.xml` sets `maven.compiler.source/target` to `21`. Tomcat must also run on JDK 21+ (set `JAVA_HOME` accordingly) or it cannot load the compiled classes. |
| Maven | **3.9.x** recommended | No Maven Wrapper (`mvnw`) is included, so Maven must be installed and on `PATH`. First build needs internet access to download dependencies from Maven Central. |
| Apache Tomcat | **11.x** | Spring 7 requires Jakarta EE 11 / Servlet 6.1 (see [Technologies Used](#technologies-used)). Tomcat also provides the JSP engine the form page needs. |
| Git | any recent version | To clone the repository. |
| curl | any (optional) | Only for the [Verification](#verification) commands; a browser works too. |

Check your toolchain before building — Maven must report Java 21+:

```bash
java -version    # expect 21 or newer
mvn -version     # expect Maven 3.9.x and "Java version: 21..." (or newer)
```

If `mvn -version` shows an older Java than `java -version`, Maven is using a different `JAVA_HOME` — fix `JAVA_HOME` to point at the JDK 21+ installation first.

### Step 1 — Clone

```bash
git clone "https://github.com/Sami-Regragui-Work/spring-mvc-demo.git"
cd spring-mvc-demo
```

### Step 2 — Build the WAR

```bash
mvn clean package
```

This compiles the code and produces **`target/demo.war`** (the `<finalName>demo</finalName>` in `pom.xml` is what fixes the context path to `/demo`). Expect `BUILD SUCCESS`. There are no tests to run (see [Testing & CI/CD](#testing)), so nothing else is required before deploying.

### Step 3 — Deploy to Tomcat and start it

Copy the WAR into Tomcat's `webapps/` directory and start Tomcat. Tomcat auto-deploys any WAR it finds there; the file name becomes the context path (`demo.war` → `/demo`).

Linux/macOS (adjust the Tomcat path to your installation):

```bash
export CATALINA_HOME="/path/to/apache-tomcat-11.x"   # placeholder: your Tomcat folder
cp target/demo.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"
```

Windows (Command Prompt / PowerShell):

```bat
set CATALINA_HOME=C:\path\to\apache-tomcat-11.x
copy target\demo.war "%CATALINA_HOME%\webapps\"
"%CATALINA_HOME%\bin\startup.bat"
```

Wait a few seconds, then confirm deployment in Tomcat's log (`$CATALINA_HOME/logs/catalina.out` on Linux/macOS): look for a line like `Deployment of web application archive [.../webapps/demo.war] has finished`. If instead you see `SEVERE` / context-start errors, see [Troubleshooting](#troubleshooting).

### Step 4 — Open the app

Tomcat listens on port **8080** by default, so with the packaged WAR:

| Page | URL |
| ---- | --- |
| Root (redirects `302` to the form) | <http://localhost:8080/demo/> |
| JSP user-creation form | <http://localhost:8080/demo/users/new> |
| JSON API — list users | <http://localhost:8080/demo/api/users> |

Then run the checks in [Verification](#verification) to confirm everything works.

### Redeploying after a code change

Stop Tomcat, delete **both** the WAR and the exploded directory Tomcat created from it (otherwise Tomcat may keep serving the old code), rebuild, and copy again:

```bash
"$CATALINA_HOME/bin/shutdown.sh"
rm -rf "$CATALINA_HOME/webapps/demo" "$CATALINA_HOME/webapps/demo.war"
mvn clean package
cp target/demo.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"
```

> Running from an IDE instead: deploy the exploded WAR artifact to a local Tomcat 11 run configuration (JDK 21+). The context path may then differ (e.g. `/spring_mvc_war_exploded`), and every URL in this README changes accordingly — replace `/demo` with your IDE's context path.

---

## <div id="configuration">⚙️ Configuration</div>

The application reads **no configuration files and no environment variables** — there is no `application.properties`, `.env`, or secret to set, and no login/account of any kind. Everything is fixed in code or in `pom.xml`:

| Setting | Value | Where it is set |
| ------- | ----- | --------------- |
| Context path | `/demo` | `<finalName>demo</finalName>` in `pom.xml` → WAR named `demo.war`. Rename the WAR before copying it to `webapps/` to change the path (e.g. `ROOT.war` serves at `/`). |
| HTTP port | `8080` (Tomcat default) | Tomcat's `conf/server.xml` (`<Connector port="8080" .../>`) — change it there if 8080 is taken, and use the new port in all URLs. |
| View resolution | `user-form` → `/WEB-INF/views/user-form.jsp` | `WebConfig.configureViewResolvers` |
| Root redirect | `GET /` → `302` → `/users/new` | `WebConfig.addViewControllers` |
| Seed data | 2 users (ids `1`, `2`) created at startup | `UserRepositoryImp` constructor; in-memory only, reset on restart |
| Default list size | `10` (`?size=N` overrides) | `UserController.getAll` (`@RequestParam(defaultValue = "10")`) |

---

## <div id="verification">✅ Verification</div>

With Tomcat running and the WAR deployed, these checks prove the whole flow (adjust host/port/context path if you changed them):

```bash
# 1. Root redirects to the form (expect: HTTP 302, Location: .../demo/users/new)
curl -i http://localhost:8080/demo/

# 2. Seeded users are listed as JSON (expect: 200 and a 2-element array, ids 1 and 2)
curl http://localhost:8080/demo/api/users

# 3. Fetch one user (expect: 200 with that user) and a missing one (expect: 404, empty body)
curl -i http://localhost:8080/demo/api/users/1
curl -i http://localhost:8080/demo/api/users/999

# 4. Create a user via the API (expect: 201 Created and the new user with id 3 on a fresh start)
curl -i -X POST http://localhost:8080/demo/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Test User", "email": "test@example.com"}'

# 5. Invalid input is rejected (expect: 400 — blank name and malformed email)
curl -i -X POST http://localhost:8080/demo/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "", "email": "not-an-email"}'

# 6. The JSP form renders (expect: 200 and HTML containing a <form> posting to /demo/users)
curl -i http://localhost:8080/demo/users/new
```

In a browser: open <http://localhost:8080/demo/>, submit the form with a valid name/email, and you should be redirected to the JSON user list including your new user. Submit with an invalid email and the form re-renders with an inline error instead. Note that duplicate emails are **not** rejected (no uniqueness rule in this demo), so creating the same user twice succeeds.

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

## <div id="testing">🧪 Testing & CI/CD</div>

-   **Automated tests:** none are included (there is no `src/test` and no test dependency in `pom.xml`). `mvn test` succeeds trivially because there is nothing to run; behaviour is verified manually with the [Verification](#verification) checklist above.
-   **CI/CD:** no pipeline is configured in this repository (no GitHub Actions workflow or other CI files). Build and deployment are manual: `mvn clean package`, then copy `target/demo.war` to Tomcat as described in [Getting Started](#getting-started).

---

## <div id="troubleshooting">🧯 Troubleshooting & Common Pitfalls</div>

| Symptom | Likely cause & fix |
| ------- | ------------------ |
| `invalid target release: 21` during `mvn package` | Maven is running on JDK < 21. Point `JAVA_HOME` at a JDK 21+ and confirm with `mvn -version`. |
| Tomcat starts but `/demo/...` returns `404` | WAR not deployed or wrong context path. Check `webapps/` contains `demo.war`, look for deployment errors in `logs/catalina.out`, and remember the path comes from the WAR file name (an IDE deployment may use a different one). |
| Context fails to start / `SEVERE` errors mentioning servlet or Jakarta classes | Wrong container generation: Tomcat 9 uses `javax.*`, and Spring 7 needs Jakarta EE 11 / Servlet 6.1. Use **Tomcat 11.x** running on JDK 21+. |
| `Address already in use` / port 8080 busy | Another process (often a previous Tomcat) holds 8080. Stop it, or change the connector port in Tomcat's `conf/server.xml` and adjust all URLs. |
| Old behaviour after redeploying a rebuilt WAR | Tomcat kept the exploded `webapps/demo/` directory. Stop Tomcat, delete both `demo.war` and the `demo/` folder, then copy the new WAR (see "Redeploying" above). |
| Form page shows raw JSP / `500` on `/users/new` but the API works | The container has no JSP engine or the WAR was deployed to a servlet-only container. Use a full Tomcat 11 (it bundles Jasper, the JSP engine). |
| `400` on `POST /api/users` | Expected for invalid input: `name` must be non-blank and `email` non-blank and well-formed; also send `Content-Type: application/json` with a JSON body. |
| `500` for `GET /api/users?size=-1` | Known demo limitation: a negative `size` reaches `Stream.limit(...)`, which throws. Use `size >= 0`. |
| Users disappeared / ids restarted at `1` | Expected: storage is in-memory and reseeded on every restart; there is no database. |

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

**Tech stack:** Java 21 | Spring MVC 7.0.9 | JSP | Jackson 2.22.3 | Hibernate Validator 8.0.6.Final | Maven | Tomcat 11  
**Goal:** Make classic Spring MVC's request lifecycle visible — one small user flow, shown as both a JSON API and a server-rendered form.
