# SOLID - modul flota

## F1 - Schemat bazy danych, encje i repozytoria

### S - Single Responsibility Principle

Pliki:
- `model/Kategoria.java`
- `model/Samochod.java`
- `model/StatusSamochodu.java`
- `repozytorium/KategoriaRepository.java`
- `repozytorium/SamochodRepository.java`

Encje Kategoria i Samochod reprezentuja dane domenowe.
StatusSamochodu definiuje dozwolone statusy samochodu.
Repozytoria odpowiadaja za dostep do bazy danych.

Rozdzielenie modelu danych od dostepu do bazy pozwala
zmieniac te elementy niezaleznie od siebie.


## F2 - Kategorie samochodow

### D - Dependency Inversion Principle

`serwis/KategoriaService.java` przyjmuje w konstruktorze interfejs
`repozytorium/KategoriaRepository.java`. Spring Data JPA dostarcza implementacje
w aplikacji, a `KategoriaServiceTest` podstawia atrape repozytorium. Dzieki temu
testy sprawdzaja logike serwisu bez uruchamiania bazy danych.


## F3 - Dodawanie, pobieranie i filtrowanie samochodow

### S - Single Responsibility Principle

`web/SamochodController.java` obsluguje HTTP, a
`serwis/SamochodService.java` sprawdza rok produkcji i wybiera sposob
pobrania samochodow. Zmiana zakresu lat dotyczy serwisu niezaleznie
od sposobu zwracania odpowiedzi HTTP.

### D - Dependency Inversion Principle

`serwis/SamochodService.java` przyjmuje `Clock` przez konstruktor.
Aplikacja uzywa zegara z konfiguracji, a `SamochodServiceTest` uzywa
zegara stalego do sprawdzania granic lat niezaleznie od daty uruchomienia.


## F4 - Zmiana statusu i katalog samochodow

### S - Single Responsibility Principle

`model/Samochod.java` pilnuje, aby wycofany samochod zachowal swoj status.
`serwis/SamochodService.java` zarzadza transakcja i pobiera samochod z blokada
zapisu, aby jednoczesne zadania zmiany statusu nie ominely tej reguly.

### I - Interface Segregation Principle

`serwis/KatalogSamochodowService.java` implementuje tylko operacje odczytu
z `api/KatalogSamochodow.java`. Modul wypozyczen moze sprawdzic dostepnosc
i stawke dobowa bez zaleznosci od operacji zmiany statusu.

## F5 - Test funkcjonalny floty

### S - Single Responsibility Principle

`web/KategoriaController.java` i `web/SamochodController.java` obsluguja
osobne zasoby HTTP. `web/ScenariuszFlotyIT.java` laczy ich operacje przez
HTTP i sprawdza cykl zycia samochodu. Regula wycofania pozostaje w
`model/Samochod.java`, a scenariusz sprawdza jej skutek przez odpowiedz
409 i ponowny odczyt statusu.

## F6 - Dokumentacja OpenAPI

Przyklady SOLID z kodu modulu:

| Zasada | Pliki i klasy | Zastosowanie |
| --- | --- | --- |
| S - Single Responsibility | `web/SamochodController.java` (`SamochodController`), `model/Samochod.java` (`Samochod`) | Kontroler mapuje zadania HTTP, a encja pilnuje, aby wycofany samochod zachowal status. |
| D - Dependency Inversion | `serwis/SamochodService.java` (`SamochodService`), `serwis/SamochodServiceTest.java` (`SamochodServiceTest`, w `src/test`) | Serwis przyjmuje `Clock` przez konstruktor, wiec test ustala biezacy rok bez zmiany logiki produkcyjnej. |
| I - Interface Segregation | `api/KatalogSamochodow.java` (`KatalogSamochodow`), `serwis/KatalogSamochodowService.java` (`KatalogSamochodowService`) | Modul wypozyczen odczytuje dostepnosc i stawke przez interfejs katalogu. Operacja zmiany statusu jest w osobnym serwisie. |

Po uruchomieniu aplikacji zgodnie z [instrukcja](../../INSTALACJA.md) otworz
Swagger UI pod adresem `http://localhost:8080/swagger-ui.html`. Rozwin operacje,
wybierz **Try it out** i uzyj **Execute**, aby wyslac zapytanie.

1. Utworz kategorie przez `POST /api/kategorie`. Odpowiedz `201` zawiera
   identyfikator i stawke dobowa. [Zrzut tworzenia kategorii](../zrzuty/flota/swagger-kategoria-201.png).
2. Uzyj identyfikatora jako `kategoriaId` w `POST /api/samochody`.
   Nowy samochod ma status `DOSTEPNY`, a naglowek `Location` wskazuje jego adres.
   Liste mozna filtrowac po `kategoriaId` i `status`.
   [Zrzut operacji samochodow](../zrzuty/flota/swagger-samochody.png).
3. W `PATCH /api/samochody/{id}/status` ustaw `W_SERWISIE`, przywroc
   `DOSTEPNY`, a nastepnie ustaw `WYCOFANY`. Ponowna proba ustawienia
   `DOSTEPNY` zwraca `409` z opisem bledu w formacie `ProblemDetail`.
   [Zrzut konfliktu statusu](../zrzuty/flota/swagger-status-409.png).
