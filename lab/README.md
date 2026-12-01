# Workshop lab

## Import into IntelliJ IDEA

Open the folder containing `pom.xml` as a Maven project and select JDK 21.
Under **Settings → Build, Execution, Deployment → Build Tools → Maven**, set
**Maven home path** to **Use Maven wrapper** (Maven 3.9.11), then reload all
Maven projects.

## Run with PostgreSQL

With a JDK (17 or newer) and Docker running, execute:

```sh
docker compose up -d
./mvnw spring-boot:run
```

The application uses the `prod` profile by default. Open `http://localhost:8080/workshops`.

To inspect PostgreSQL from IntelliJ IDEA, create a PostgreSQL data source with host `localhost`, port `5432`, database `workshops`, and username and password `workshops`. The JDBC URL is `jdbc:postgresql://localhost:5432/workshops`. The app also accepts `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for an existing database.

## Run with H2

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Open `http://localhost:8080/h2-console` and connect with JDBC URL `jdbc:h2:mem:workshops`, user `sa`, and an empty password.

The `instructor`, `workshop`, and `registration` tables are generated at startup. Each database starts with three instructors and ten workshops. H2 data lasts for the life of the app, and PostgreSQL data is stored in the Compose volume.

Run the tests with `./mvnw test`.
