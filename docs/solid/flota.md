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
