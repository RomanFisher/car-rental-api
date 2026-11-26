# Plan projektu

## Podzial

| Osoba | Modul | Schemat danych | Zadania |
|---|---|---|---|
| RomanFisher | wypozyczenia i czesc wspolna | `wypozyczenia` | [RomanFisher-wypozyczenia.md](RomanFisher-wypozyczenia.md) |
| Artsiom-Piatnitski | flota | `flota` | [Artsiom-Piatnitski-flota.md](Artsiom-Piatnitski-flota.md) |
| OleksandrPyrlyk | klienci | `klienci` | [OleksandrPyrlyk-klienci.md](OleksandrPyrlyk-klienci.md) |

Kazda osoba spelnia wymagania samodzielnie: wlasny schemat danych, funkcje REST w warstwach Controller, Service i Repository, testy jednostkowe, integracyjne i funkcjonalne.

## Struktura pakietow

```
pl.wypozyczalnia
├── wspolne          obsluga bledow, zegar
├── konfiguracja     konfiguracja aplikacji
├── flota            api, web, serwis, repozytorium, model
├── klienci          api, web, serwis, repozytorium, model
└── wypozyczenia     web, serwis, repozytorium, model
```

## Umowy miedzy modulami

Modul wypozyczenia korzysta z pozostalych tylko przez interfejsy z pakietow `api`. Nie importuje ich encji ani repozytoriow i nie ma kluczy obcych miedzy schematami.

Interfejsy powstaja w zadaniu W0, przed praca nad modulami:

```java
package pl.wypozyczalnia.flota.api;

public interface KatalogSamochodow {
    Optional<DaneSamochodu> znajdz(Long samochodId);
    List<DaneSamochodu> pobierzDostepneDoWynajmu();
}

public record DaneSamochodu(Long id, String numerRejestracyjny, String marka, String model,
                            BigDecimal stawkaDobowa, boolean dostepny) {
}
```

```java
package pl.wypozyczalnia.klienci.api;

public interface WeryfikacjaKlientow {
    WynikWeryfikacji sprawdz(Long klientId, LocalDate dataRozpoczecia, LocalDate dataZwrotu);
}

public record WynikWeryfikacji(boolean klientIstnieje, List<String> powodyOdmowy) {
    public boolean mozeWynajac() {
        return klientIstnieje && powodyOdmowy.isEmpty();
    }
}
```

Zmiana interfejsu wymaga zgody wlasciciela modulu i osoby, ktora go uzywa. Pakiety `api` naleza do czesci wspolnej (patrz punkt 9 w `ZASADY_PRACY.md`).

## Wspolny format bledow

Odpowiedzi bledow maja format `ProblemDetail`.

| Sytuacja | Kod |
|---|---|
| niepoprawne dane wejsciowe | 400 |
| brak zasobu | 404 |
| konflikt (duplikat, zajety termin, zly stan) | 409 |
| dane poprawne, ale reguly nie pozwalaja | 422 |

## Kolejnosc prac

Kazda osoba realizuje swoje zadania w kolejnosci numerow. Zaleznosci miedzy osobami:

- W0 musi byc scalone jako pierwsze;
- W3 wymaga F4 i K4 (implementacje interfejsow). Do tego czasu W1 i W2 powstaja niezaleznie;
- W5 wymaga gotowych modulow floty i klientow.

## Kryteria oceny a nasze zadania

| Kryterium | Gdzie to widac |
|---|---|
| historia commitow | galaz i commit kazdej osoby na kazde zadanie |
| Pull Request | kazde zadanie to osobny Pull Request z przegladem |
| SOLID | `docs/solid/`, strategie cen (W2), reguly wynajmu (K3) |
| czysty kod | lista kontrolna w `ZASADY_PRACY.md` |
| testy jednostkowe | zadania logiki w kazdym module |
| testy integracyjne | repozytoria i endpointy z baza w kontenerze |
| testy funkcjonalne | F5, K5, W5 |
