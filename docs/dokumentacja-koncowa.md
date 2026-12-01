# Dokumentacja koncowa: wypozyczalnia samochodow

REST API wypozyczalni samochodow przygotowane przez trzyosobowy zespol. Instrukcja uruchomienia: [INSTALACJA.md](../INSTALACJA.md).

## 1. Technologie

Java 21, Spring Boot 4.1, Spring Data JPA, PostgreSQL 17, Flyway, springdoc-openapi (Swagger UI), JUnit Jupiter 6.0.3, Mockito, Testcontainers, ArchUnit, Checkstyle, JaCoCo, Maven, GitHub Actions.

## 2. Zespol

| Osoba | Modul | Schemat bazy | Zadania |
|---|---|---|---|
| RomanFisher | wypozyczenia i czesc wspolna | `wypozyczenia` | W0-W6, D0-D3, K7 |
| s101749-droid | flota | `flota` | F1-F6 |
| OleksandrPyrlyk | klienci | `klienci` | K1-K6 |

## 3. Architektura

Aplikacja ma trzy moduly. Kazdy ma warstwy `web` (kontrolery), `serwis` (logika), `repozytorium` (dostep do danych) i `model` (encje), a to, z czego korzystaja inni, wystawia w pakiecie `api`.

```mermaid
flowchart LR
    W[wypozyczenia] -->|KatalogSamochodow| F[flota]
    W -->|WeryfikacjaKlientow| K[klienci]
    F --> BF[(schemat flota)]
    K --> BK[(schemat klienci)]
    W --> BW[(schemat wypozyczenia)]
```

Kod modulu nie importuje encji ani repozytoriow innych modulow. Zaleznosci klas i granice modulow w Javie sprawdza `ArchitekturaTest`.

W bazie nie ma kluczy obcych miedzy schematami, bo nie tworza ich migracje Flyway. `ArchitekturaTest` tego nie sprawdza, poniewaz nie analizuje SQL.

| Tabela | Najwazniejsze ograniczenia |
|---|---|
| `flota.kategoria` | unikalna nazwa, stawka dobowa wieksza od zera |
| `flota.samochod` | unikalny numer rejestracyjny, klucz obcy na kategorie, dozwolone statusy |
| `klienci.klient` | unikalny email i numer prawa jazdy |
| `wypozyczenia.wypozyczenie` | `data_do` po `data_od`, dozwolone statusy, brak nakladajacych sie aktywnych terminow samochodu |

Schemat tworza migracje Flyway w `src/main/resources/db/migration/<modul>/`.

## 4. API

Bledy maja format `ProblemDetail`. Pelny opis zapytan i odpowiedzi jest w Swagger UI (`http://localhost:8080/swagger-ui.html`).

| Modul | Metoda i adres | Odpowiedzi |
|---|---|---|
| flota | `POST /api/kategorie` | 201, 400, 409 |
| flota | `GET /api/kategorie` | 200 |
| flota | `POST /api/samochody` | 201, 400, 404, 409 |
| flota | `GET /api/samochody?kategoriaId=&status=` | 200, 400 |
| flota | `GET /api/samochody/{id}` | 200, 404 |
| flota | `PATCH /api/samochody/{id}/status` | 200, 400, 404, 409 |
| klienci | `POST /api/klienci` | 201, 400, 409 |
| klienci | `GET /api/klienci/{id}` | 200, 404 |
| klienci | `GET /api/klienci?nazwisko=` | 200, 400 |
| klienci | `PUT /api/klienci/{id}` | 200, 400, 404, 409 |
| klienci | `PATCH /api/klienci/{id}/blokada` | 200, 400, 404 |
| klienci | `GET /api/klienci/{id}/uprawnienia?od=&do=` | 200, 400, 404 |
| wypozyczenia | `GET /api/wypozyczenia/wolne-samochody?od=&do=` | 200, 400 |
| wypozyczenia | `POST /api/wypozyczenia` | 201, 400, 404, 409, 422 |
| wypozyczenia | `GET /api/wypozyczenia/{id}` | 200, 404 |
| wypozyczenia | `GET /api/wypozyczenia?klientId=` | 200, 400 |
| wypozyczenia | `POST /api/wypozyczenia/{id}/wydanie` | 200, 404, 409 |
| wypozyczenia | `POST /api/wypozyczenia/{id}/zwrot` | 200, 404, 409 |
| wypozyczenia | `POST /api/wypozyczenia/{id}/anulowanie` | 200, 404, 409 |

Reguly biznesowe kazdego modulu: [flota](zadania/s101749-droid-flota.md), [klienci](zadania/OleksandrPyrlyk-klienci.md), [wypozyczenia](zadania/RomanFisher-wypozyczenia.md).

## 5. Zastosowane techniki

### SOLID

| Zasada | Gdzie |
|---|---|
| S, jedna odpowiedzialnosc | `RezerwacjaService`, `DostepnoscService`, `WypozyczenieService`, `ObslugaWypozyczeniaService`; `KlientService` i `WeryfikacjaKlientowService`; `GlobalnaObslugaBledow` |
| O, otwarte-zamkniete | `StrategiaCeny` i `KalkulatorCeny` (nowy rabat to nowa klasa); `RegulaWynajmu` i `RegulyWynajmuService` (nowa regula to nowa klasa) |
| L, podstawienie Liskov | `CenaStandardowa`, `CenaTygodniowa`, `CenaMiesieczna`; implementacje `RegulaWynajmu` |
| I, segregacja interfejsow | `KatalogSamochodow` (tylko odczyt), `WeryfikacjaKlientow` (jedna metoda) |
| D, odwrocenie zaleznosci | `RezerwacjaService` zalezy od interfejsow z `api`; serwisy dostaja `Clock` przez konstruktor |

Opisy z uzasadnieniem: [flota](solid/flota.md), [klienci](solid/klienci.md), [wypozyczenia](solid/wypozyczenia.md).

### Spojnosc danych

- reguly pilnowane takze przez baze: `UNIQUE`, `CHECK`, klucz obcy i ograniczenie `EXCLUDE` (`ex_wypozyczenie_nakladanie`), ktore nie pozwala dwom rownoleglym rezerwacjom zajac tego samego terminu;
- blokada wiersza (`PESSIMISTIC_WRITE`) przy zmianie statusu samochodu, danych klienta i statusu wypozyczenia;
- transakcje w serwisach, sprawdzane testami bez transakcji testowej (`ZmianaStatusuIT`, `ObslugaTransakcjeIT`).

### Czysty kod i automatyczne sprawdzanie

- DTO jako rekordy, encje nie wychodza z kontrolerow, wstrzykiwanie przez konstruktor;
- Checkstyle (nazwy, dlugosc metod i linii, stale zamiast liczb) i ArchUnit (warstwy i granice modulow) w `./mvnw verify`;
- sprawdzenie `zasady` na GitHub: autor zmienia tylko swoj modul (opiekun projektu moze zmieniac wszystkie pliki), jeden commit z kodem zadania i numerem Issue;
- CI uruchamia testy przy kazdym Pull Request.

## 6. Praca w Git

Zasady: [ZASADY_PRACY.md](../ZASADY_PRACY.md). Jedna Issue to jedna galaz, jeden commit i jeden Pull Request, scalany przez merge commit po zatwierdzeniu przez inna osobe. Poczatkowa konfiguracje projektu zrobiono bezposrednimi commitami, zanim te zasady zaczely obowiazywac.

Liczba commitow na `develop` (bez merge):

```
    18	RomanFisher
     6	Artsiom-Piatnitski
     6	OleksandrPyrlyk
```

Scalone Pull Requesty (ostatnia kolumna: ile razy przeglad zwrocil prace do poprawy):

| PR | Tytul | Autor | Zatwierdzil | Zwroty |
|---|---|---|---|---|
| #23 | D0: Zasady pracy w zespole i podzial zadan | RomanFisher | OleksandrPyrlyk | - |
| #24 | W0: Interfejsy miedzy modulami i wspolna obsluga bledow | RomanFisher | OleksandrPyrlyk | - |
| #26 | D1: Ochrona modulow i automatyczne sprawdzanie zasad | RomanFisher | OleksandrPyrlyk | 1 |
| #27 | K1: Dodaj schemat bazy i repozytorium klientow | OleksandrPyrlyk | RomanFisher | 1 |
| #28 | W1: Dodaj schemat wypozyczen i zapytanie o nakladajace sie terminy | RomanFisher | OleksandrPyrlyk | - |
| #29 | K2: Dodaj rejestracje i pobieranie klienta | OleksandrPyrlyk | RomanFisher | 1 |
| #30 | K3: Dodaj reguly wynajmu dla klienta | OleksandrPyrlyk | RomanFisher | - |
| #31 | W2: Dodaj strategie cen i naliczanie kary | RomanFisher | OleksandrPyrlyk | - |
| #32 | K4: Dodaj weryfikacje i obsluge danych klienta | OleksandrPyrlyk | RomanFisher | 1 |
| #34 | D2: Popraw login autora modulu floty | RomanFisher | OleksandrPyrlyk | - |
| #35 | K5: Dodaj funkcjonalny scenariusz klienta | OleksandrPyrlyk | RomanFisher | 1 |
| #36 | K6: Uzupelnij dokumentacje modulu klientow | OleksandrPyrlyk | RomanFisher | - |
| #37 | F1: Dodaj schemat bazy i repozytoria floty | s101749-droid | RomanFisher | 1 |
| #38 | F2: Dodaj obsluge kategorii samochodow | s101749-droid | RomanFisher | 1 |
| #39 | F3: Dodaj dodawanie, pobieranie i filtrowanie samochodow | s101749-droid | RomanFisher | 1 |
| #40 | F4: Dodaj zmiane statusu i katalog samochodow | s101749-droid | RomanFisher | 1 |
| #41 | F5: Dodaj funkcjonalny scenariusz floty | s101749-droid | RomanFisher | - |
| #42 | W3: Dodaj rezerwacje i wyszukiwanie wolnych samochodow | RomanFisher | s101749-droid | 1 |
| #44 | K7: Odrzucaj daty klienta spoza zakresu bazy | RomanFisher | s101749-droid | - |
| #45 | F6: Uzupelnij dokumentacje modulu floty | s101749-droid | RomanFisher | - |
| #46 | W4: Dodaj wydanie, zwrot, anulowanie i liste wypozyczen klienta | RomanFisher | s101749-droid | - |
| #47 | W5: Dodaj funkcjonalny scenariusz calej aplikacji | RomanFisher | s101749-droid | - |
| #49 | D3: Odrzucaj ulamki w polach liczb calkowitych | RomanFisher | s101749-droid | - |
| #50 | W6: Dodaj dokumentacje koncowa | RomanFisher | s101749-droid | 1 |

Przyklady bledow znalezionych w przegladzie przed scaleniem: przepelnienie ceny przy dlugiej rezerwacji (#42), brak transakcji niewykrywany przez testy (#40), testy przepuszczajace brak walidacji (#39).

<details>
<summary>Historia galezi develop (git log --graph)</summary>

```
*   Merge pull request #50 funkcja/dokumentacja-koncowa
|\
| * W6: Dodaj dokumentacje koncowa
|/
*   Merge pull request #49 poprawka/wspolne-liczby-calkowite
|\
| * D3: Odrzucaj ulamki w polach liczb calkowitych
|/
*   Merge pull request #47 funkcja/wypozyczenia-testy-funkcjonalne
|\
| * W5: Dodaj funkcjonalny scenariusz calej aplikacji
|/
*   Merge pull request #46 funkcja/wypozyczenia-obsluga
|\
| * W4: Dodaj wydanie, zwrot, anulowanie i liste wypozyczen klienta
|/
*   Merge pull request #45 funkcja/flota-dokumentacja
|\
| * F6: Uzupelnij dokumentacje modulu floty
|/
*   Merge pull request #44 poprawka/klienci-zakres-dat
|\
| * K7: Odrzucaj daty klienta spoza zakresu bazy
|/
*   Merge pull request #42 funkcja/wypozyczenia-rezerwacja
|\
| * W3: Dodaj rezerwacje i wyszukiwanie wolnych samochodow
|/
*   Merge pull request #41 funkcja/flota-testy-funkcjonalne
|\
| * F5: Dodaj funkcjonalny scenariusz floty
|/
*   Merge pull request #40 funkcja/flota-status-i-katalog
|\
| * F4: Dodaj zmiane statusu i katalog samochodow
|/
*   Merge pull request #39 funkcja/flota-samochody
|\
| * F3: Dodaj dodawanie, pobieranie i filtrowanie samochodow
|/
*   Merge pull request #38 funkcja/flota-kategorie
|\
| * F2: Dodaj obsluge kategorii samochodow
|/
*   Merge pull request #37 funkcja/flota-schemat
|\
| * F1: Dodaj schemat bazy i repozytoria floty
|/
*   Merge pull request #36 funkcja/klienci-dokumentacja
|\
| * K6: Uzupelnij dokumentacje modulu klientow
|/
*   Merge pull request #35 funkcja/klienci-testy-funkcjonalne
|\
| * K5: Dodaj funkcjonalny scenariusz klienta
|/
*   Merge pull request #32 funkcja/klienci-weryfikacja
|\
| * K4: Dodaj weryfikacje i obsluge danych klienta
|/
*   Merge pull request #34 poprawka/wspolne-login-floty
|\
| * D2: Popraw login autora modulu floty
|/
*   Merge pull request #31 funkcja/wypozyczenia-ceny
|\
| * W2: Dodaj strategie cen i naliczanie kary
* |   Merge pull request #30 funkcja/klienci-reguly
|\ \
| |/
|/|
| * K3: Dodaj reguly wynajmu dla klienta
|/
*   Merge pull request #29 funkcja/klienci-rejestracja
|\
| * K2: Dodaj rejestracje i pobieranie klienta
|/
*   Merge pull request #28 funkcja/wypozyczenia-schemat
|\
| * W1: Dodaj schemat wypozyczen i zapytanie o nakladajace sie terminy
|/
*   Merge pull request #27 funkcja/klienci-schemat
|\
| * K1: Dodaj schemat bazy i repozytorium klientow
|/
*   Merge pull request #26 funkcja/d1-ochrona-modulow
|\
| * D1: Dodaj ochrone modulow i automatyczne sprawdzanie zasad
|/
*   Merge pull request #24 funkcja/w0-wspolne-interfejsy
|\
| * W0: Dodaj interfejsy miedzy modulami i wspolna obsluge bledow
|/
*   Merge pull request #23 dokumentacja/organizacja-zespolu
|\
| * D0: Dodaj zasady pracy w zespole i podzial zadan
|/
* Dodaj budowanie i testy w GitHub Actions
* Dodaj opis projektu i instrukcje instalacji
* Dodaj dokumentacje API w Swagger UI
* Dodaj test integracyjny polaczenia z baza i raport pokrycia JaCoCo
* Skonfiguruj baze PostgreSQL w Docker Compose i polaczenie aplikacji
* Dodaj szkielet projektu Spring Boot
```

</details>

## 7. Testy

| Czesc | Jednostkowe (`*Test`) | Integracyjne i funkcjonalne (`*IT`) |
|---|---|---|
| flota | 20 | 45 |
| klienci | 21 | 19 |
| wypozyczenia | 55 | 46 |
| czesc wspolna i cala aplikacja | 17 | 5 |
| **razem** | **113** | **115** |

Testy funkcjonalne przez HTTP: `ScenariuszFlotyIT`, `ScenariuszKlientaIT` i `ScenariuszWypozyczalniIT` (wszystkie trzy moduly razem). Testy integracyjne uzywaja PostgreSQL w kontenerze.

Pokrycie kodu (JaCoCo):

| Testy | Linie | Rozgalezienia |
|---|---|---|
| jednostkowe | 71,0% | 67,2% |
| integracyjne | 97,0% | 73,3% |

Fragment logu `./mvnw verify`:

```
[INFO] You have 0 Checkstyle violations.
[INFO] --- surefire:3.5.6:test (default-test) ---
[INFO] Tests run: 113, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- failsafe:3.5.6:integration-test (default) ---
[INFO] Tests run: 115, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 8. Logi aplikacji

Uruchomienie na pustej bazie:

```
INFO  o.f.c.i.command.DbValidate - Successfully validated 5 migrations (execution time 00:00.015s)
INFO  o.f.c.i.command.DbMigrate - Migrating schema "public" to version "202611262146 - utworz schemat klienci"
INFO  o.f.c.i.command.DbMigrate - Migrating schema "public" to version "202611262327 - utworz schemat wypozyczen"
INFO  o.f.c.i.command.DbMigrate - Migrating schema "public" to version "202611270658 - utworz schemat floty"
INFO  o.f.c.i.command.DbMigrate - Migrating schema "public" to version "202611271515 - zabron nakladajacych sie wypozyczen"
INFO  o.f.c.i.command.DbMigrate - Migrating schema "public" to version "202611271623 - poszerz kolumne kary"
INFO  o.f.c.i.command.DbMigrate - Successfully applied 5 migrations to schema "public", now at version v202611271623 (execution time 00:00.085s)
INFO  o.s.b.tomcat.TomcatWebServer - Tomcat started on port 8080 (http) with context path '/'
INFO  p.w.WypozyczalniaApplication - Started WypozyczalniaApplication in 5.107 seconds (process running for 5.593)
```

Zapytania z pokazu (logowanie `DispatcherServlet` na poziomie `DEBUG`):

```
POST  /api/kategorie  ->  201 CREATED
POST  /api/samochody  ->  201 CREATED
POST  /api/klienci  ->  201 CREATED
GET   /api/wypozyczenia/wolne-samochody?od=2026-11-27&do=2026-12-04  ->  200 OK
POST  /api/wypozyczenia  ->  201 CREATED
POST  /api/wypozyczenia  ->  409 CONFLICT
PATCH /api/klienci/1/blokada  ->  200 OK
POST  /api/wypozyczenia  ->  422 UNPROCESSABLE_CONTENT
PATCH /api/klienci/1/blokada  ->  200 OK
POST  /api/wypozyczenia/1/wydanie  ->  200 OK
POST  /api/wypozyczenia/1/zwrot  ->  200 OK
POST  /api/wypozyczenia  ->  201 CREATED
POST  /api/wypozyczenia/2/anulowanie  ->  200 OK
GET   /api/wypozyczenia?klientId=1  ->  200 OK
```

## 9. Zrzuty ekranu

Zrzuty pochodza ze Swagger UI dzialajacej aplikacji i zawieraja wylacznie fikcyjne dane.

### Flota

![Utworzenie kategorii, 201](zrzuty/flota/swagger-kategoria-201.png)

![Operacje na samochodach](zrzuty/flota/swagger-samochody.png)

![Proba przywrocenia wycofanego samochodu, 409](zrzuty/flota/swagger-status-409.png)

### Klienci

![Rejestracja klienta, 201](zrzuty/koncowe/rejestracja-klienta-201.png)

![Operacje modulu klienci](zrzuty/klienci/swagger-operacje.png)

![Parametry i odpowiedzi weryfikacji](zrzuty/klienci/swagger-uprawnienia.png)

### Wypozyczenia

![Wolne samochody w terminie, 200](zrzuty/wypozyczenia/wolne-samochody-200.png)

![Rezerwacja z rabatem tygodniowym, 201](zrzuty/wypozyczenia/rezerwacja-201.png)

![Druga rezerwacja tego samego terminu, 409](zrzuty/wypozyczenia/zajety-termin-409.png)

![Zablokowany klient, 422 z powodami](zrzuty/wypozyczenia/odmowa-weryfikacji-422.png)

![Wydanie samochodu, 200](zrzuty/wypozyczenia/wydanie-200.png)

Przed kolejnym zrzutem daty tego wypozyczenia przesunieto w bazie pokazowej o 9 dni wstecz, bo spozniony zwrot wymaga uplywu czasu. Dzieki temu zwrot jest spozniony o 2 dni, a kara wynosi 2 x 150 = 300.

![Spozniony zwrot z kara, 200](zrzuty/wypozyczenia/spozniony-zwrot-200.png)

![Anulowanie rezerwacji, 200](zrzuty/wypozyczenia/anulowanie-200.png)

![Historia wypozyczen klienta, 200](zrzuty/wypozyczenia/historia-klienta-200.png)

## 10. Ograniczenia i mozliwy rozwoj

- brak logowania i uprawnien: kazdy moze wywolac kazdy endpoint;
- kara liczona jest wedlug aktualnej stawki kategorii, a nie stawki z dnia rezerwacji;
- brak edycji i usuwania kategorii oraz samochodow;
- listy nie sa stronicowane.

## 11. Wydanie

Wersja `1.0.0` powstaje z galezi `release/1.0.0`: Pull Request do `main` zatwierdzony przez dwie osoby, tag `v1.0.0` i wydanie na GitHub z plikiem `.jar`.
