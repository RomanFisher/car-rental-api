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
| flota | samochody i kategorie | `flota` |
| klienci | rejestracja klientow, weryfikacja prawa jazdy | `klienci` |
| wypozyczenia | wolne samochody, rezerwacje, wydanie, zwrot, naliczanie ceny | `wypozyczenia` |

## Uruchomienie

Pelna instrukcja: [INSTALACJA.md](INSTALACJA.md).

```bash
docker compose up -d
./mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Praca w zespole

- zasady galezi, commitow i przegladu: [ZASADY_PRACY.md](ZASADY_PRACY.md)
- podzial zadan i terminy: [docs/zadania/00-plan.md](docs/zadania/00-plan.md)
