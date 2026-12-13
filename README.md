# Gestion Commerciale — Java EE Web Application

Academic web application for managing the sales process, from customer orders to delivery, invoicing, payments and history tracking.

## Features

- Authentication and role-based access control
- Dashboard and sales activity history
- Customer and product management
- Order creation and tracking
- Delivery notes and invoice management
- Payment and settlement tracking
- SQL Server persistence through JDBC

## Technology stack

- Java (Jakarta EE)
- Servlets and JSP
- JavaBeans
- JDBC
- Microsoft SQL Server
- Apache Tomcat 10.1+ / 11
- Maven

## Project structure

```text
src/main/java/tn/isgt/
  model/       Domain models
  dao/         JDBC data access objects
  controller/  HTTP servlets
  filter/      Authentication and authorization
  util/        Database connection and utilities
src/main/webapp/
  WEB-INF/jsp/ JSP views
  css/         Stylesheets
src/main/resources/
  db.properties  Local database configuration template
sql/
  gestion_ventes.sql  Database schema and sample data
DOCUMENTATION.md      Design, business rules and test scenarios
```

## Prerequisites

- JDK 17 or newer
- Apache Tomcat 10.1 or 11 (Jakarta namespace)
- Microsoft SQL Server (Express is sufficient)
- NetBeans or another Maven-compatible IDE

## Setup

1. Create the SQL Server database by running `sql/gestion_ventes.sql` in SQL Server Management Studio.
2. Edit `src/main/resources/db.properties` with your local SQL Server URL, username and password.
3. Replace every `CHANGE_ME_*_PASSWORD` placeholder in the SQL script and `db.properties` with your own strong local passwords before running the SQL script. The seed accounts use placeholder passwords that you must set yourself.
4. Open the project as a Maven project in NetBeans.
5. Build and deploy it to Tomcat.
6. Open `http://localhost:8080/ProjetCommercialJEE/`.

> The database script creates a SQL login for local development. Do not reuse a development password in production. The sample login accounts and their credentials, if present in the SQL seed data, are for demonstration only and should be changed before any real deployment.

## Documentation

See [`DOCUMENTATION.md`](DOCUMENTATION.md) for the data model, business rules, implementation details and test scenarios.

## Security note

Real credentials and local build outputs are intentionally excluded. Configure your own database credentials locally and never commit them.

## Contributors

Academic group project developed by:
- Takwa Kbaier
- Eya Feki
- Fatma Ben Hamouda

