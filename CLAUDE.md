# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

MThree course final group project: a restaurant management and ordering system. Customers can sign up and log in, reserve tables, order from the menu, pay, and view past orders. Admins can add or remove dishes, change prices and see reservations. It has two separate apps plus SQL scripts:

- `restaurant-be/`: Spring Boot 3.4 REST API (Java 17, Maven, Spring Data JPA, MySQL)
- `restaurant-fe/`: React 19 single-page app (Create React App / react-scripts, react-router-dom v7)
- `Database/`: MySQL schema (`restaurantdb-initialise.sql`), seed data (`restaurantdb-data.sql`) and an ERD image

`out/` and `.idea/` are IDE artifacts, not source.

## Running locally

All three pieces must run together. The ports are hard-coded.

1. **Database**: MySQL on `localhost:3306`. Run `Database/restaurantdb-initialise.sql`, then `Database/restaurantdb-data.sql`. The init script drops and recreates `restaurantdb`. The backend connects as `root` / `RootRoot` (see `restaurant-be/src/main/resources/application.properties`).
2. **Backend** (from `restaurant-be/`): `./mvnw spring-boot:run` (`mvnw.cmd` on Windows). It serves on `:8080` under `/api`.
3. **Frontend** (from `restaurant-fe/`): `npm install`, then `npm start`. It serves on `:3000`.

## Tests

- Backend: `./mvnw test`. Run one test with `./mvnw test -Dtest=RestaurantApplicationTests#testLogin`.
  - All backend tests are in `RestaurantApplicationTests.java`. It is a `@WebMvcTest(RestaurantController.class)` that mocks every DAO and service with `@MockitoBean`, so the tests need no database. When you add a new `@Autowired` dependency to the controller, add a matching `@MockitoBean` here, or the test context will fail to load.
- Frontend: `npm test` (Jest, in watch mode). `src/App.test.js` is still the unmodified Create React App placeholder, which looks for "learn react", so it fails.

## Architecture

**Backend layering:** a single controller, `controller/RestaurantController.java`, holds every endpoint. It calls services (`service/*Service` interfaces with `*ServiceImpl` implementations) for client, item and reservation logic. Order and checkout logic lives directly in the controller and calls DAOs itself. DAOs are Spring Data `JpaRepository` interfaces, and custom queries are written as **native SQL** with `@Query(nativeQuery = true)`.

**Naming and persistence:** the DB uses camelCase table and column names (e.g. `restaurantClient.clientId`, `item.itemName`). `application.properties` sets `PhysicalNamingStrategyStandardImpl` so Hibernate keeps those names as written and does not convert them to snake_case. Native queries must use those exact names. Most entity classes have lowercase class names (`item`, `orders`, `reservation`, `restaurantClient`, `paymentDetails`).

**Orders flow:**
- `GET /api/client/active/{id}` returns the client's open order, or creates one. An order counts as open while its `paymentDetails` is null.
- `POST /api/{orderid}/additem/{itemid}` adds items to the order, through the `orders` ↔ `item` many-to-many relationship (the `OrdersItems` join).
- `POST /api/{orderid}/checkout` (body: `paymentMethod`, `paypalTransactionId`) totals the item prices, creates `paymentDetails` and attaches it to the order, which closes it.

**Auth:** there is none on the server. Spring Security is commented out in `pom.xml`, and only `spring-security-crypto` is used to hash passwords. `/api/login` returns the client object. The frontend stores `clientId` in `localStorage` and passes it in URLs on later calls. The frontend decides admin status from `client.admin`, fetched from `GET /api/client/{id}`. Admin UI (adding and deleting items) only appears in `Menu.jsx`. The server does not enforce admin rights.

**Frontend:** routes are declared in `src/App.js`. Each page is a self-contained component under `src/Components/Assets/<Page>/` with its own CSS. There is no shared API client or state library. Each component calls `fetch` with a hard-coded `http://localhost:8080/api/...` URL, so a change to an endpoint means finding every place it is called with grep. CORS allows only `http://localhost:3000` (`config/WebConfig.java`). Menu images are served from `public/Images/`.
