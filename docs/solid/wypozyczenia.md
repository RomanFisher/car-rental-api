# SOLID: czesc wspolna i modul wypozyczenia (RomanFisher)

## Czesc wspolna

### Odwrocenie zaleznosci (D)

`flota/api/KatalogSamochodow.java`, `klienci/api/WeryfikacjaKlientow.java`

Modul wypozyczen zalezy od interfejsow, a nie od encji, repozytoriow ani klas serwisow innych modulow. Implementacje mozna zmienic albo zastapic atrapa w tescie bez zmian w wypozyczeniach.

`wspolne/CzasKonfiguracja.java`

Serwisy dostaja `Clock` przez konstruktor zamiast pytac system o date, wiec reguly zalezne od dzisiejszego dnia daja sie testowac.

### Segregacja interfejsow (I)

`KatalogSamochodow` ma tylko dwie operacje odczytu, a `WeryfikacjaKlientow` jedna. Uzytkownik interfejsu nie zalezy od metod dodawania czy edycji, ktorych nie potrzebuje.

### Pojedyncza odpowiedzialnosc (S)

`wspolne/blad/GlobalnaObslugaBledow.java`

Zamiana wyjatkow na odpowiedzi HTTP jest w jednym miejscu. Kontrolery i serwisy nie buduja odpowiedzi o bledach.

## Modul wypozyczenia

### Pojedyncza odpowiedzialnosc (S)

`wypozyczenia/model/Wypozyczenie.java`, `wypozyczenia/repozytorium/WypozyczenieRepository.java`, `wypozyczenia/model/StatusWypozyczenia.java`

Encja opisuje stan wypozyczenia i jego mapowanie na tabele, repozytorium odpowiada tylko za zapis i wyszukiwanie. To, ktore statusy zajmuja samochod, jest zapisane w jednym miejscu, w `StatusWypozyczenia`.

`wypozyczenia/serwis/RezerwacjaService.java`, `DostepnoscService.java`, `WypozyczenieService.java`

Rezerwowanie, ustalanie wolnych samochodow i odczyt wypozyczen to osobne klasy. Zmiana reguly zajetosci dotyczy tylko `DostepnoscService` i zapytania w repozytorium.

`wypozyczenia/model/Wypozyczenie.java`, `wypozyczenia/serwis/ObslugaWypozyczeniaService.java`

Dozwolone przejscia statusow pilnuje encja, a serwis tylko laczy je z danymi floty, kalkulatorem kary i transakcja. Wydanie, zwrot i anulowanie maja tez osobny kontroler.

### Odwrocenie zaleznosci (D)

`wypozyczenia/model/Wypozyczenie.java`

Wypozyczenie przechowuje tylko `klientId` i `samochodId`, bez relacji do encji i kluczy obcych innych modulow. Dane o kliencie i samochodzie modul pobiera przez interfejsy z pakietow `api`.

`wypozyczenia/serwis/RezerwacjaService.java`

Serwis dostaje przez konstruktor interfejsy `KatalogSamochodow` i `WeryfikacjaKlientow`, wiec nie zna klas floty ani klientow. `RezerwacjaServiceTest` podstawia atrapy i sprawdza wszystkie odmowy bez bazy danych.

`ScenariuszWypozyczalniIT`

Serwisy dostaja `Clock` przez konstruktor, dlatego test calej aplikacji moze przesunac date i sprawdzic spozniony zwrot bez zmian w kodzie produkcyjnym.

### Otwarte-zamkniete (O)

`wypozyczenia/serwis/cena/StrategiaCeny.java`, `wypozyczenia/serwis/cena/KalkulatorCeny.java`

Kalkulator dostaje liste strategii i wybiera te z najwyzszym pasujacym progiem. Nowy rabat to nowa klasa z adnotacja `@Component`, bez zmian w kalkulatorze.

### Podstawienie Liskov (L)

`wypozyczenia/serwis/cena/CenaStandardowa.java`, `CenaTygodniowa.java`, `CenaMiesieczna.java`

Kazda strategia spelnia ten sam kontrakt (prog i cena z dwoma miejscami po przecinku), wiec kalkulator uzywa ich wymiennie i nie sprawdza, z ktora klasa pracuje.
