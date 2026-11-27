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
