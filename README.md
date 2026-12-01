# Wypozyczalnia samochodow

[![Budowanie i testy](https://github.com/RomanFisher/car-rental-api/actions/workflows/ci.yml/badge.svg)](https://github.com/RomanFisher/car-rental-api/actions/workflows/ci.yml)
[![Wydanie](https://img.shields.io/github/v/release/RomanFisher/car-rental-api?label=wydanie)](https://github.com/RomanFisher/car-rental-api/releases/latest)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6db33f)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791)

REST API wypozyczalni samochodow, przygotowane przez trzyosobowy zespol jako projekt koncowy. Pokazuje prace zespolowa w Git, czysty kod, zasady SOLID i testy na trzech poziomach.

Aplikacja prowadzi samochod przez caly cykl: od dodania do floty, przez sprawdzenie klienta i rezerwacje z cena, po wydanie, zwrot i kare za spoznienie.

## Co potrafi

- **flota**: kategorie ze stawka dobowa, samochody, zmiana statusu (`DOSTEPNY`, `W_SERWISIE`, `WYCOFANY`)
- **klienci**: rejestracja, edycja, blokada i weryfikacja: wiek, staz i waznosc prawa jazdy (odmowa podaje wszystkie powody naraz)
- **wypozyczenia**: wolne samochody w terminie, rezerwacja z rabatem za dlugosc, wydanie, zwrot z kara, anulowanie, historia klienta
- bledy w jednym formacie `ProblemDetail`: 400, 404, 409, 422
- pelny opis API w Swagger UI

## Szybki start

Wymagane: JDK 21 i Docker. Mavena nie trzeba instalowac.

```bash
docker compose up -d          # PostgreSQL 17 na porcie 5433
./mvnw spring-boot:run        # Flyway tworzy schematy, aplikacja na porcie 8080
```

Swagger UI: http://localhost:8080/swagger-ui.html

Gotowy plik `.jar` jest w [wydaniu v1.0.0](https://github.com/RomanFisher/car-rental-api/releases/tag/v1.0.0). Pelna instrukcja i rozwiazywanie problemow: [INSTALACJA.md](INSTALACJA.md).

## Przyklad

Rezerwacja na 7 dob samochodu ze stawka dobowa 100:

```http
POST /api/wypozyczenia
{ "klientId": 1, "samochodId": 1, "dataOd": "2026-11-27", "dataDo": "2026-12-04" }
```

```json
201 Created
Location: /api/wypozyczenia/1

{ "id": 1, "status": "REZERWACJA", "cenaPlanowana": 630, "kara": 0, ... }
```

Cena to 7 x 100 z rabatem 10%. Druga rezerwacja tego samego terminu daje `409`, a rezerwacja dla zablokowanego klienta daje `422` z lista powodow. Zrzuty ekranu calego scenariusza sa w [dokumentacji koncowej](docs/dokumentacja-koncowa.md#9-zrzuty-ekranu).

## Architektura

Modularny monolit: trzy moduly w jednej aplikacji, kazdy z wlasnym schematem bazy. Moduly rozmawiaja ze soba tylko przez interfejsy z pakietu `api`.

```mermaid
flowchart LR
    W[wypozyczenia] -->|KatalogSamochodow| F[flota]
    W -->|WeryfikacjaKlientow| K[klienci]
    F --> BF[(schemat flota)]
    K --> BK[(schemat klienci)]
    W --> BW[(schemat wypozyczenia)]
```

- warstwy w kazdym module: `web` (kontrolery) -> `serwis` (logika i transakcje) -> `repozytorium` (Spring Data JPA) -> `model` (encje)
- kontrolery zwracaja DTO jako rekordy, nigdy encje
- brak kluczy obcych miedzy schematami: modul nie siega do cudzych tabel
- granice modulow i warstw sprawdza automatycznie `ArchitekturaTest` (ArchUnit)

## Najciekawsze rozwiazania

| Problem | Rozwiazanie | Gdzie |
|---|---|---|
| dwie rownolegle rezerwacje tego samego terminu | ograniczenie `EXCLUDE` w PostgreSQL na zakresie dat (`btree_gist`), naruszenie `23P01` zamieniane na 409 | migracja `zabron_nakladajacych_sie_wypozyczen`, `RezerwacjaService` |
| rownolegla zmiana statusu | blokada wiersza `PESSIMISTIC_WRITE` w transakcji, sprawdzona testem bez transakcji testowej | `WypozyczenieRepository`, `ObslugaTransakcjeIT` |
| nowe progi cenowe bez zmiany kodu | wzorzec strategii: `StrategiaCeny` i `KalkulatorCeny` (zasada O) | `wypozyczenia/serwis/cena` |
| nowe reguly dla klienta bez zmiany kodu | lista implementacji `RegulaWynajmu` (zasada O) | `klienci/serwis/reguly` |
| testy zalezne od dzisiejszej daty | `Clock` wstrzykiwany przez konstruktor, w testach staly zegar albo atrapa | `CzasKonfiguracja`, `ScenariuszWypozyczalniIT` |
| moduly zalezne od siebie nawzajem | male interfejsy w pakiecie `api` (zasady I i D) | `KatalogSamochodow`, `WeryfikacjaKlientow` |

Opis zasad SOLID z uzasadnieniem: [flota](docs/solid/flota.md), [klienci](docs/solid/klienci.md), [wypozyczenia](docs/solid/wypozyczenia.md).

## Najwazniejsze reguly

| Regula | Wartosc |
|---|---|
| cena | do 6 dob stawka dobowa, od 7 dob rabat 10%, od 30 dob rabat 20% |
| kara za spoznienie | 150% stawki dobowej za kazdy dzien po terminie |
| klient | co najmniej 21 lat, prawo jazdy od roku i wazne do dnia zwrotu, brak blokady |
| termin | od dzisiaj, najpozniej za 5 lat; w dniu zwrotu samochod mozna wydac kolejnemu klientowi |
| statusy | `REZERWACJA` -> `WYDANE` -> `ZAKONCZONE` albo `REZERWACJA` -> `ANULOWANE` |

Pelne reguly kazdego modulu: [flota](docs/zadania/s101749-droid-flota.md), [klienci](docs/zadania/OleksandrPyrlyk-klienci.md), [wypozyczenia](docs/zadania/RomanFisher-wypozyczenia.md).

## Testy i jakosc

| | Liczba | Pokrycie linii |
|---|---|---|
| jednostkowe (`*Test`, Mockito) | 113 | 71% |
| integracyjne i funkcjonalne (`*IT`, PostgreSQL w Testcontainers) | 115 | 97% |

- testy funkcjonalne przez HTTP dla kazdego modulu oraz `ScenariuszWypozyczalniIT` dla calej aplikacji: od dodania samochodu do spoznionego zwrotu z kara
- `./mvnw verify` uruchamia wszystkie testy, ArchUnit, Checkstyle i raporty JaCoCo
- GitHub Actions buduje i testuje kazdy Pull Request

## Zespol

| Osoba | Za co odpowiada | Zadania | Przeglada Pull Requesty od |
|---|---|---|---|
| [RomanFisher](https://github.com/RomanFisher) | modul wypozyczen, czesc wspolna (interfejsy, obsluga bledow), konfiguracja projektu i CI, dokument koncowy i wydanie | [W0-W6](docs/zadania/RomanFisher-wypozyczenia.md) | s101749-droid |
| [s101749-droid](https://github.com/s101749-droid) | modul floty: kategorie, samochody, statusy, `KatalogSamochodow` | [F1-F6](docs/zadania/s101749-droid-flota.md) | OleksandrPyrlyk |
| [OleksandrPyrlyk](https://github.com/OleksandrPyrlyk) | modul klientow: rejestracja, reguly wynajmu, `WeryfikacjaKlientow` | [K1-K6](docs/zadania/OleksandrPyrlyk-klienci.md) | RomanFisher |

Kazda osoba przygotowala dla swojego modulu schemat danych, funkcje REST w warstwach Controller, Service i Repository, testy jednostkowe, integracyjne i funkcjonalne oraz opis zastosowanych zasad SOLID.

## Jak pracowalismy

- **jedna Issue = jedna galaz = jeden commit = jeden Pull Request**, scalany przez merge commit po rebase na aktualny `develop`
- kazdy Pull Request przeglada i zatwierdza inna osoba; [24 scalone Pull Requesty](docs/dokumentacja-koncowa.md#6-praca-w-git), 11 razy praca wrocila do poprawy
- chronione galezie `main` i `develop`: wymagane zielone testy i zatwierdzenie
- sprawdzenie `zasady` na GitHub pilnuje, zeby autor zmienial tylko swoj modul i mial jeden opisany commit
- wydanie przez galaz `release/1.0.0`, zatwierdzone przez dwie osoby, z tagiem `v1.0.0`

## Dokumentacja

| Dokument | Zawartosc |
|---|---|
| [dokumentacja-koncowa.md](docs/dokumentacja-koncowa.md) | architektura, API, techniki, historia Git, testy, logi i zrzuty ekranu |
| [INSTALACJA.md](INSTALACJA.md) | uruchomienie, testy, konfiguracja, typowe problemy |
| [ZASADY_PRACY.md](ZASADY_PRACY.md) | galezie, commity, przeglad kodu, granice modulow |
| [docs/zadania/00-plan.md](docs/zadania/00-plan.md) | plan, umowy miedzy modulami i kolejnosc prac |
