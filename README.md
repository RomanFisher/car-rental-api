# Wypozyczalnia samochodow

REST API wypozyczalni samochodow. Projekt koncowy: praca zespolowa w Git, czysty kod, zasady SOLID oraz testy.

## Technologie

- Java 21, Spring Boot
- Spring Data JPA, PostgreSQL, migracje Flyway
- Swagger UI (springdoc-openapi)
- JUnit Jupiter 6, Testcontainers, JaCoCo
- Maven

## Moduly

| Modul | Zakres | Schemat danych |
|---|---|---|
| flota | samochody i kategorie | `flota` |
| klienci | rejestracja klientow, weryfikacja prawa jazdy | `klienci` |
| wypozyczenia | wolne samochody, rezerwacje, wydanie, zwrot, naliczanie ceny | `wypozyczenia` |

## Podzial pracy

| Osoba | Za co odpowiada | Zadania | Przeglada Pull Requesty od |
|---|---|---|---|
| [RomanFisher](https://github.com/RomanFisher) | modul wypozyczen, czesc wspolna (interfejsy, obsluga bledow), konfiguracja projektu i CI, dokument koncowy i wydanie | [W0-W6](docs/zadania/RomanFisher-wypozyczenia.md) | s101749-droid |
| [s101749-droid](https://github.com/s101749-droid) | modul floty: kategorie, samochody, statusy, `KatalogSamochodow` | [F1-F6](docs/zadania/s101749-droid-flota.md) | OleksandrPyrlyk |
| [OleksandrPyrlyk](https://github.com/OleksandrPyrlyk) | modul klientow: rejestracja, reguly wynajmu, `WeryfikacjaKlientow` | [K1-K6](docs/zadania/OleksandrPyrlyk-klienci.md) | RomanFisher |

Kazda osoba przygotowuje dla swojego modulu: schemat danych, funkcje REST w warstwach Controller, Service i Repository, testy jednostkowe, integracyjne i funkcjonalne oraz opis zastosowanych zasad SOLID.

## Uruchomienie

Pelna instrukcja: [INSTALACJA.md](INSTALACJA.md).

```bash
docker compose up -d
./mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Praca w zespole

- zasady galezi, commitow i przegladu: [ZASADY_PRACY.md](ZASADY_PRACY.md)
- plan, umowy miedzy modulami i kolejnosc prac: [docs/zadania/00-plan.md](docs/zadania/00-plan.md)
- dokumentacja koncowa z opisem technik, logami i zrzutami: [docs/dokumentacja-koncowa.md](docs/dokumentacja-koncowa.md)
