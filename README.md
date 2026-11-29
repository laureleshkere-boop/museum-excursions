# Организация выставок в музее — планирование экскурсий (ЛР 4.2)

Java 17+, Spring Boot 3.5.16, Spring Web MVC, Spring Data JPA (Hibernate), Thymeleaf, Jakarta Validation, H2 (файловый режим).

## Запуск

```
mvn spring-boot:run
```

или из IntelliJ IDEA: открыть `pom.xml` как проект и запустить `MuseumApplication`.

- Приложение: http://localhost:8080 (открывается список экскурсий)
- Консоль БД: http://localhost:8080/h2-console
  JDBC URL `jdbc:h2:file:./data/museumdb`, пользователь `sa`, пароль пустой
- Файл БД создаётся в каталоге `data/` рядом с проектом; данные сохраняются между запусками.
  Чтобы вернуть тестовые данные, остановите приложение и удалите каталог `data/`.

## Слои

`model` (сущности) → `repository` → `service` (`@Transactional`) → `web` (MVC-контроллеры) → `templates` (Thymeleaf).
