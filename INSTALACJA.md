# Instrukcja instalacji i uruchomienia

## 1. Wymagania

| Narzedzie | Wersja | Do czego sluzy |
|---|---|---|
| Git | dowolna aktualna | pobranie projektu |
| JDK (np. Eclipse Temurin) | 21 | kompilacja i uruchomienie aplikacji |
| Docker z Docker Compose | dowolna aktualna | baza danych PostgreSQL i testy integracyjne |

Mavena nie trzeba instalowac. Projekt zawiera Maven Wrapper (`mvnw`), ktory sam pobiera wlasciwa wersje przy pierwszym uruchomieniu.

Sprawdzenie wersji:

```bash
git --version
java -version
docker --version
docker compose version
```

Polecenie `java -version` powinno pokazac wersje 21. Zmienna `JAVA_HOME` powinna wskazywac katalog JDK 21.

## 2. Pobranie projektu

```bash
git clone https://github.com/RomanFisher/car-rental-api.git
cd car-rental-api
```

## 3. Uruchomienie bazy danych

```bash
docker compose up -d
docker compose ps
```

Baza dziala na porcie `5433` (nie na domyslnym `5432`, zeby nie kolidowac z inna instalacja PostgreSQL). Poczekaj, az stan kontenera bedzie `healthy`.

## 4. Uruchomienie aplikacji

Linux i macOS:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell lub cmd):

```bat
mvnw.cmd spring-boot:run
```

Aplikacja dziala pod adresem `http://localhost:8080`.

Zamiast Mavena mozna uruchomic plik `.jar` z wydania na GitHub (nadal potrzebna jest baza z kroku 3):

```bash
java -jar car-rental-api-1.0.0.jar
```

## 5. Sprawdzenie dzialania

Projekt nie ma wlasnego interfejsu graficznego. Do prezentacji i recznego sprawdzania sluzy Swagger UI:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- opis API w formacie JSON: `http://localhost:8080/v3/api-docs`

## 6. Testy

Docker musi byc uruchomiony, poniewaz testy integracyjne same tworza tymczasowa baze (Testcontainers). Baza z kroku 3 nie jest do tego potrzebna.

| Polecenie | Co uruchamia |
|---|---|
| `./mvnw test` | testy jednostkowe (klasy `*Test`) |
| `./mvnw verify` | testy jednostkowe i integracyjne (klasy `*IT`) oraz raporty pokrycia |

Raporty pokrycia kodu (JaCoCo) po `./mvnw verify`:

- testy jednostkowe: `target/site/jacoco/index.html`
- testy integracyjne: `target/site/jacoco-it/index.html`

## 7. Konfiguracja

Wartosci domyslne mozna zmienic zmiennymi srodowiskowymi:

| Zmienna | Wartosc domyslna |
|---|---|
| `BAZA_URL` | `jdbc:postgresql://localhost:5433/wypozyczalnia` |
| `BAZA_UZYTKOWNIK` | `wypozyczalnia` |
| `BAZA_HASLO` | `wypozyczalnia` |

Domyslne haslo sluzy tylko do pracy lokalnej.

## 8. Zatrzymanie

Aplikacje zatrzymuje `Ctrl+C`. Baze:

```bash
docker compose down
```

Usuniecie bazy razem z danymi:

```bash
docker compose down -v
```

## 9. Najczestsze problemy

| Objaw | Rozwiazanie |
|---|---|
| `JAVA_HOME is not defined correctly` | ustaw `JAVA_HOME` na katalog JDK 21 |
| `Connection refused` przy starcie aplikacji | uruchom baze: `docker compose up -d` |
| `port is already allocated` dla 5433 | zwolnij port albo zmien go w `docker-compose.yml` i w `BAZA_URL` |
| Port 8080 jest zajety | `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` |
| Testy integracyjne zglaszaja brak Dockera | uruchom Docker i sprawdz `docker ps` |
