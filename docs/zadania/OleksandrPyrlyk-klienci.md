# Modul klienci (OleksandrPyrlyk)

Pakiet: `pl.wypozyczalnia.klienci`. Schemat bazy: `klienci`. Sprawdza: Artsiom-Piatnitski.

## Dane

`klienci.klient`: `id`, `imie`, `nazwisko`, `email` (unikalny), `data_urodzenia`, `numer_prawa_jazdy` (unikalny), `prawo_jazdy_od`, `prawo_jazdy_wazne_do`, `zablokowany`.

W testach i przykladach tylko zmyslone dane osobowe.

## Endpointy

| Metoda i adres | Opis | Odpowiedzi |
|---|---|---|
| `POST /api/klienci` | rejestracja | 201, 400, 409 |
| `GET /api/klienci/{id}` | dane klienta | 200, 404 |
| `GET /api/klienci?nazwisko=` | wyszukiwanie | 200 |
| `PUT /api/klienci/{id}` | zmiana danych | 200, 400, 404, 409 |
| `PATCH /api/klienci/{id}/blokada` | blokada i odblokowanie | 200, 404 |
| `GET /api/klienci/{id}/uprawnienia?od=&do=` | czy moze wynajac | 200, 400, 404 |

## Reguly wynajmu

Klient moze wynajac samochod, gdy:

1. ma co najmniej 21 lat w dniu rozpoczecia;
2. ma prawo jazdy co najmniej rok w dniu rozpoczecia;
3. prawo jazdy jest wazne do dnia zwrotu wlacznie;
4. nie jest zablokowany.

Kazda regula to osobna klasa ze wspolnym interfejsem `RegulaWynajmu`, a serwis dostaje ich liste. Nowa regula nie wymaga zmian w serwisie (zasada otwarte-zamkniete). Odmowa zawiera wszystkie powody, nie tylko pierwszy.

## Zadania

| Nr | Galaz | Zakres | Kryteria przyjecia |
|---|---|---|---|
| K1 | `funkcja/klienci-schemat` | migracja schematu, encja, repozytorium | aplikacja startuje; test integracyjny zapisuje i odczytuje klienta; unikalnosc email i prawa jazdy |
| K2 | `funkcja/klienci-rejestracja` | rejestracja i pobieranie, DTO, walidacja | 201, 400, 409 zgodnie z tabela; testy jednostkowe i integracyjne |
| K3 | `funkcja/klienci-reguly` | `RegulaWynajmu` i 4 implementacje | kazda regula ma testy graniczne (dokladnie 21 lat, dzien przed) z ustalonym `Clock` |
| K4 | `funkcja/klienci-weryfikacja` | implementacja `WeryfikacjaKlientow`, endpoint uprawnien, blokada, edycja, wyszukiwanie | brak klienta, jedna i kilka przyczyn odmowy sprawdzone w testach |
| K5 | `funkcja/klienci-testy-funkcjonalne` | scenariusz: rejestracja, sprawdzenie, blokada, ponowne sprawdzenie | jeden test `*IT` przechodzi caly scenariusz przez HTTP |
| K6 | `funkcja/klienci-dokumentacja` | `docs/solid/klienci.md`, zrzuty ekranu, opis w Swaggerze | co najmniej 3 przyklady SOLID z nazwami plikow |

## Przykladowe testy

- `klientWDniu21UrodzinMozeWynajac`
- `prawoJazdyWygasajacePrzedZwrotemBlokujeWynajem`
- `odmowaZawieraWszystkiePowody`
