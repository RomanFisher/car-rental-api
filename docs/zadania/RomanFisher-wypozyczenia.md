# Modul wypozyczenia i czesc wspolna (RomanFisher)

Pakiet: `pl.wypozyczalnia.wypozyczenia`. Schemat bazy: `wypozyczenia`. Sprawdza: OleksandrPyrlyk.

## Dane

`wypozyczenia.wypozyczenie`: `id`, `klient_id`, `samochod_id`, `data_od`, `data_do`, `data_zwrotu`, `status` (`REZERWACJA`, `WYDANE`, `ZAKONCZONE`, `ANULOWANE`), `cena_planowana`, `kara`, `utworzono`.

## Endpointy

| Metoda i adres | Opis | Odpowiedzi |
|---|---|---|
| `GET /api/wypozyczenia/wolne-samochody?od=&do=` | samochody wolne w terminie | 200, 400 |
| `POST /api/wypozyczenia` | rezerwacja | 201, 400, 404, 409, 422 |
| `GET /api/wypozyczenia/{id}` | jedno wypozyczenie | 200, 404 |
| `GET /api/wypozyczenia?klientId=` | wypozyczenia klienta | 200 |
| `POST /api/wypozyczenia/{id}/wydanie` | wydanie samochodu | 200, 404, 409 |
| `POST /api/wypozyczenia/{id}/zwrot` | zwrot i rozliczenie | 200, 404, 409 |
| `POST /api/wypozyczenia/{id}/anulowanie` | anulowanie | 200, 404, 409 |

## Reguly

- `data_do` pozniejsza niz `data_od`, `data_od` nie z przeszlosci, `data_do` najpozniej za 5 lat;
- cena nie moze przekroczyc 99999999.99, inaczej 400;
- liczba dob to roznica dni miedzy `data_od` i `data_do`;
- samochod musi byc dostepny i nie moze miec innego aktywnego wypozyczenia w tym terminie; zwrot i nowe wydanie tego samego dnia sa dozwolone;
- dwoch rownoleglych rezerwacji tego samochodu na nakladajace sie terminy nie mozna zapisac: pilnuje tego ograniczenie `ex_wypozyczenie_nakladanie` w bazie (409);
- samochod wydany i niezwrocony po `data_do` jest zajety w kazdym terminie, dopoki nie zostanie zwrocony; nieodebrana rezerwacja po terminie go nie blokuje;
- klient musi przejsc weryfikacje, inaczej 422 z lista powodow;
- cena: do 6 dob stawka dobowa, od 7 dob rabat 10%, od 30 dob rabat 20%;
- kara za spoznienie: 150% stawki dobowej za kazdy dzien po `data_do`;
- przejscia: `REZERWACJA` -> `WYDANE` -> `ZAKONCZONE`; `REZERWACJA` -> `ANULOWANE`; inne to 409;
- samochod wydaje sie od `data_od` do dnia przed `data_do`, tylko gdy jest dostepny we flocie i zostal zwrocony po poprzednim wypozyczeniu (inaczej 409);
- data zwrotu to dzien przyjecia samochodu, a kara liczona jest wedlug aktualnej stawki dobowej;
- kwoty jako `BigDecimal` z dwoma miejscami.

## Zadania

| Nr | Galaz | Zakres | Kryteria przyjecia |
|---|---|---|---|
| W0 | `funkcja/w0-wspolne-interfejsy` | interfejsy z `00-plan.md`, obsluga bledow `ProblemDetail`, bean `Clock`, kolejnosc migracji Flyway | projekt sie buduje; test formatu bledu; pozostali moga zaczac prace |
| W1 | `funkcja/wypozyczenia-schemat` | migracja, encja, repozytorium, zapytanie o nakladajace sie terminy | testy integracyjne zapytania: przed, po, w srodku, styk dat, anulowane |
| W2 | `funkcja/wypozyczenia-ceny` | `StrategiaCeny` i implementacje, naliczanie kary | testy graniczne 6/7 i 29/30 dob oraz kara 0, 1 i wiele dni |
| W3 | `funkcja/wypozyczenia-rezerwacja` | rezerwacja i wolne samochody przez interfejsy innych modulow | testy jednostkowe z atrapami interfejsow; 409 i 422 sprawdzone |
| W4 | `funkcja/wypozyczenia-obsluga` | wydanie, zwrot, anulowanie, lista klienta | wszystkie przejscia stanow w testach |
| W5 | `funkcja/wypozyczenia-testy-funkcjonalne` | scenariusz calej aplikacji: samochod, klient, rezerwacja, wydanie, spozniony zwrot | jeden test `*IT` przez HTTP z trzema modulami |
| W6 | `funkcja/dokumentacja-koncowa` | `docs/solid/wypozyczenia.md`, dokument koncowy z logami i zrzutami, wydanie | dokument obejmuje wszystkie moduly |

## Przykladowe testy

- `nieMoznaZarezerwowacZajetegoSamochodu`
- `siodmaDobaWlaczaRabat`
- `spoznionyZwrotNaliczaKare`
