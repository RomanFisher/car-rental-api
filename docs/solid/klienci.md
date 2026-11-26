# SOLID: modul klienci

## Pojedyncza odpowiedzialnosc (S)

`klienci/model/Klient.java` opisuje stan klienta i jego mapowanie na tabele `klienci.klient`.
`klienci/repozytorium/KlientRepository.java` udostepnia operacje zapisu i odczytu klientow za posrednictwem Spring Data JPA.
Dzieki temu zmiana sposobu wyszukiwania klientow moze pozostac w repozytorium, jesli nie zmienia sie model danych.

`klienci/web/KlientController.java` prowadzi obsluge HTTP, a `klienci/serwis/KlientService.java`
sprawdza spojnosc dat, zapisuje klienta i tlumaczy naruszenia unikalnosci na konflikty.
Zmiana kodu odpowiedzi lub naglowka HTTP pozostaje w warstwie web.

`klienci/serwis/KlientService.java` zmienia stan blokady, a
`klienci/serwis/WeryfikacjaKlientowService.java` odczytuje klienta i przekazuje go do regul.
Zmiana sposobu blokowania nie wymaga zmian w serwisie weryfikacji.

## Otwarte-zamkniete (O)

`klienci/serwis/RegulyWynajmuService.java` dostaje liste implementacji
`klienci/serwis/reguly/RegulaWynajmu.java` i zbiera ich powody odmowy.
Nowa regula zarejestrowana jako komponent Spring jest dolaczana do listy
bez zmiany kodu serwisu ani pozostalych regul.

## Odwrocenie zaleznosci (D)

`klienci/serwis/WeryfikacjaKlientowService.java` implementuje kontrakt
`klienci/api/WeryfikacjaKlientow.java`. Modul wypozyczen moze sprawdzic
uprawnienia klienta przez interfejs, bez zaleznosci od jego encji i repozytorium.

## Przyklady w Swagger UI

Po uruchomieniu aplikacji otworz [Swagger UI](http://localhost:8080/swagger-ui.html)
i rozwin grupe **Klienci**. Przyklady rejestracji i edycji zawieraja wylacznie
fikcyjne dane. Do sprawdzenia uprawnien uzyj identyfikatora zwroconego podczas
rejestracji oraz daty zwrotu pozniejszej od daty rozpoczecia.

- [Operacje modulu klienci](../zrzuty/klienci/swagger-operacje.png)
- [Rejestracja z przykladowym zapytaniem](../zrzuty/klienci/swagger-rejestracja.png)
- [Parametry i odpowiedzi weryfikacji](../zrzuty/klienci/swagger-uprawnienia.png)
