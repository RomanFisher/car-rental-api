# Wypozyczalnia samochodow

REST API wypozyczalni samochodow. Projekt koncowy: praca zespolowa w Git, czysty kod, zasady SOLID oraz testy.

## Technologie

- Java 21, Spring Boot
- Spring Data JPA, PostgreSQL, migracje Flyway
- Swagger UI (springdoc-openapi)
- JUnit 5, Testcontainers, JaCoCo
- Maven

## Moduly

| Modul | Zakres | Schemat danych |
|---|---|---|
| flota | samochody, kategorie, wyszukiwanie wolnych samochodow | `flota` |
| klienci | rejestracja klientow, weryfikacja prawa jazdy | `klienci` |
| wypozyczenia | rezerwacje, wydanie, zwrot, naliczanie ceny | `wypozyczenia` |

## Uruchomienie

Pelna instrukcja: [INSTALACJA.md](INSTALACJA.md).

```bash
docker compose up -d
./mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Zasady pracy w zespole

- galaz `main` zawiera dzialajaca wersje;
- kazda zmiana powstaje na wlasnej galezi, np. `funkcja/rejestracja-klienta`;
- do `main` trafia przez Pull Request po przejrzeniu przez inna osobe;
- jeden commit to jedna zmiana, opisana po polsku (bez znakow diakrytycznych);
- przed Pull Request: `./mvnw verify`.
