# SOLID: modul klienci

## Pojedyncza odpowiedzialnosc (S)

`klienci/model/Klient.java` opisuje stan klienta i jego mapowanie na tabele `klienci.klient`.
`klienci/repozytorium/KlientRepository.java` udostepnia operacje zapisu i odczytu klientow za posrednictwem Spring Data JPA.
Dzieki temu zmiana sposobu wyszukiwania klientow moze pozostac w repozytorium, jesli nie zmienia sie model danych.
