# SiX IAM REST Authentication Source Sample

This project demonstrates how to use the **[SiX IDaaS & IAM](https://web.iam.shuhenglianchang.com/index)** to transform a simple, bespoke authentication database into a powerful OIDC/SAML-compliant Identity Provider (IdP). This is achieved by leveraging authentication federation and defining a custom RESTful authentication source.

> [!TIP]
> We highly recommend reviewing the [Federate IdP Authentication through RESTful API Endpoints](https://doc.iam.shuhenglianchang.com/authn-fed/restful) documentation to fully grasp the data exchange protocol, security considerations, and overall request lifecycle before executing this sample.

---

## Core Features

*   **Spring Boot 3** based reference implementation.
*   Persistent **JPA Entity** mapping for `User` profiles with a dedicated `UserRepository` for fast credential lookups.
*   `/authenticate` — A secure POST endpoint that accepts an encrypted JSON Web Token (JWT) payload and validates inbound credentials against the local database.

---

## Prerequisites

Before setting up the project, ensure your local environment includes:

*   **Java Development Kit (JDK):** Version `17` or later.
*   **Database Engine:** A running **PostgreSQL** instance accessible locally.
*   **Build Tool:** Gradle *(The project comes pre-bundled with the standard Gradle wrapper `gradlew`)*.

---

## Build & Run

From the project root directory, you can boot the application using the included Gradle wrapper.

**On Linux / macOS:**
```bash
./gradlew bootRun
```

**On Windows (CMD / PowerShell):**
```bash
.\gradlew.bat bootRun
```

**To compile and run as a standalone executable JAR:**
```bash
# Build the production artifact
./gradlew bootJar

# Execute the compiled binary
java -jar build/libs/*-SNAPSHOT.jar
```

---

## Configuration & Database Setup

### Application Configuration
The default environment variables are located in `src/main/resources/application.yml`. 

*   **Server Port:** `9333`
*   **Datasource URI:** `jdbc:postgresql://127.0.0.1:5432/six-iam-authn-source`

*Note: The project automatically configures Spring Session with JDBC and utilizes PostgreSQL as the designated JPA dialect. Adjust these values in `application.yml` to match your target environment.*

### Database Initialization
Create the Postgres database and allow the application to automatically generate the required tables on startup (enabled via Hibernate's `ddl-auto: update`).

Using `psql`, you can create the database and insert a mock user for testing:

```sql
-- 1. Create the database
CREATE DATABASE "six-iam-authn-source";

-- 2. Connect to the database and insert a demo user
-- (Ensure you provide a valid UUID string for the primary key)
INSERT INTO "user" (id, username, password) 
VALUES ('550e8400-e29b-41d4-a716-446655440000', 'alice', 'password');
```

---

## API Endpoints & Implementation

### 1. Authentication Federation Handler
*   **Endpoint:** `POST /authenticate`
*   **Content-Type:** `application/x-www-form-urlencoded`
*   **Required Parameters:**
    *   `appId` *(String)* — The unique application identifier.
    *   `action` *(String)* — The requested authentication action.
    *   `encryptionKeyType` *(String)* — The negotiated encryption key schema.
    *   `jwt` *(String)* — The encrypted JSON Web Token payload.
*   **Response JSON Payload:**
    *   `status`: Returns `"Ok"` (Authorized) or `"NotFound"` (Unauthorized/Missing).
    *   `userId`: Injected into the response payload only when the status is `"Ok"`.

**Implementation Notes:**
The `AuthnSourceController` initializes a JWE decrypter to unwrap the incoming encrypted JWT. The decrypted token contains a `payload` claim (formatted as a JSON string) with `username` and `password` parameters. These are subsequently validated against the database via the `UserRepository`.

---

## Security Warnings

> [!WARNING]
> **Cryptographic Key Storage:** This source code contains a statically embedded, PEM-encoded RSA private key inside `AuthnSourceController`. This is strictly by design for local demonstration purposes and is **highly insecure** for real-world deployments. 
> 
> Before migrating this implementation to production, you must replace the hardcoded key handling with a robust secrets management solution (e.g., AWS Secrets Manager, HashiCorp Vault, or an encrypted Java KeyStore).

---

## Project Architecture

Key development files for customizing the authentication pipeline:

*   **Main Application:** `src/main/java/com/six/iam/sample/SampleApplication.java`
*   **Controller Logic:** `src/main/java/com/six/iam/sample/AuthnSourceController.java`
*   **Data Entity:** `src/main/java/com/six/iam/sample/entity/User.java`
*   **Database Repository:** `src/main/java/com/six/iam/sample/repo/UserRepository.java`

---

## License

This repository is licensed under the **Apache-2.0 License**. See the `LICENSE` file for full terms and conditions. *(Note: Ensure a `LICENSE` file is committed to the repository root prior to publishing).*

## Contact & Support

For architectural discussions, private identity federation setup, or custom enterprise integration feedback:

*   **Engineering Support:** stephen.yu@six-inno.cn
*   **Enterprise Service:** service@six-inno.cn