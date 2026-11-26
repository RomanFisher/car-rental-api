# Modul flota (Artsiom-Piatnitski)

Pakiet: `pl.wypozyczalnia.flota`. Schemat bazy: `flota`. Sprawdza: RomanFisher.

## Dane

`flota.kategoria`: `id`, `nazwa` (unikalna), `stawka_dobowa` (> 0).

`flota.samochod`: `id`, `numer_rejestracyjny` (unikalny), `marka`, `model`, `rok_produkcji`, `kategoria_id`, `status` (`DOSTEPNY`, `W_SERWISIE`, `WYCOFANY`).

## Endpointy

| Metoda i adres | Opis | Odpowiedzi |
|---|---|---|
| `POST /api/kategorie` | dodaje kategorie | 201, 400, 409 |
| `GET /api/kategorie` | lista kategorii | 200 |
| `POST /api/samochody` | dodaje samochod | 201, 400, 404 (kategoria), 409 |
| `GET /api/samochody/{id}` | jeden samochod | 200, 404 |
| `GET /api/samochody?kategoriaId=&status=` | lista z filtrami | 200 |
| `PATCH /api/samochody/{id}/status` | zmiana statusu | 200, 404, 409 |

## Reguly

- numer rejestracyjny zapisywany wielkimi literami, bez spacji; duplikat to 409;
- rok produkcji od 1990 do roku nastepnego po biezacym (uzyj wstrzyknietego `Clock`);
- nowy samochod ma status `DOSTEPNY`;
- ze statusu `WYCOFANY` nie mozna przejsc do innego.

## Zadania

| Nr | Galaz | Zakres | Kryteria przyjecia |
|---|---|---|---|
| F1 | `funkcja/flota-schemat` | migracja schematu, encje, repozytoria | aplikacja startuje; test integracyjny zapisuje i odczytuje samochod; duplikat numeru odrzucony przez baze |
| F2 | `funkcja/flota-kategorie` | Service i Controller kategorii, DTO, walidacja | 201 i 200 zgodnie z tabela; testy jednostkowe serwisu; test integracyjny endpointu |
| F3 | `funkcja/flota-samochody` | dodawanie i pobieranie samochodow, filtry | wszystkie reguly numeru i roku pokryte testami; 404 i 409 sprawdzone |
| F4 | `funkcja/flota-status-i-katalog` | zmiana statusu; implementacja `KatalogSamochodow` | przejscia statusow w testach jednostkowych; interfejs zwraca stawke z kategorii |
| F5 | `funkcja/flota-testy-funkcjonalne` | scenariusz: kategoria, samochod, serwis, powrot, wycofanie | jeden test `*IT` przechodzi caly scenariusz przez HTTP |
| F6 | `funkcja/flota-dokumentacja` | `docs/solid/flota.md`, zrzuty ekranu, opis w Swaggerze | co najmniej 3 przyklady SOLID z nazwami plikow |

## Przykladowe testy

- `nieMoznaDodacSamochoduZIstniejacymNumerem`
- `rokProdukcjiZPrzyszlosciJestOdrzucany`
- `wycofanegoSamochoduNieMoznaPrzywrocic`
