# ShopSphere

A role-based e-commerce web application built for the Database Systems project (Group X).
It is the single, consolidated, database-backed web app described in the proposal: one Spring Boot
application, a MySQL relational database (9 tables), two logins (Customer and Administrator) with
different access, and a transactional checkout.

> This module sits beside the existing microservices (`User_Service`, `orderservice`, `product_service`,
> `payment_service`) and does not change them. It reuses the same `com.academic.sports` package and the
> sports-store domain, consolidating the pieces into one runnable app for the course.

## Tech stack
- Java 21, Spring Boot 3.3 (Web, Data JPA, Security, Thymeleaf)
- MySQL 8 (primary) or H2 (quick demo)
- Thymeleaf + Bootstrap 5 server-rendered UI

## How to run

### Option A — MySQL (matches the proposal)
1. Make sure MySQL is running. Default credentials in `application.properties` are `root` / `root`
   (change them if yours differ). The `shopsphere` database is created automatically.
2. From this folder:
   ```
   mvn spring-boot:run
   ```
3. Open http://localhost:8080

### Option B — H2 in-memory (no database setup)
```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
Everything works the same; data resets when the app stops. H2 console: http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:shopsphere`).

## Demo logins (seeded on first run)
| Role      | Email              | Password    |
|-----------|--------------------|-------------|
| Admin     | admin@shop.com     | admin123    |
| Customer  | customer@shop.com  | customer123 |

You can also register a new customer from the **Register** page.

## What each role can do
- **Customer:** browse/search the catalog, add to cart, checkout (creates an order + payment in one
  transaction and decrements stock), view their own orders, and review products.
- **Administrator:** a dashboard, full product CRUD, category management, order-status updates
  (New → Paid → Shipped / Cancelled), and user management (promote/demote role, delete).

Access is enforced by Spring Security: `/admin/**` requires `ADMIN`; `/cart`, `/checkout`, `/orders`,
`/reviews` require `CUSTOMER`; the catalog and auth pages are public.

## Database
Nine tables in third normal form: `users`, `addresses`, `categories`, `products`, `cart_items`,
`orders`, `order_items`, `payments`, `reviews`. Hibernate creates them automatically on start.
A reference DDL that mirrors the entities is in [`db/schema.sql`](db/schema.sql) for the report.

## Project layout
```
src/main/java/com/academic/sports/shopsphere
  domain/      JPA entities + enums (the 9 tables)
  repository/  Spring Data JPA repositories
  service/     business logic (auth, cart, transactional checkout, reviews)
  web/         Thymeleaf MVC controllers
  config/      Spring Security + demo data seeder
src/main/resources/templates   Thymeleaf views (public, customer, admin)
db/schema.sql                  reference DDL
```
