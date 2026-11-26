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
