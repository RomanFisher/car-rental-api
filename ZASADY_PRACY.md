# Zasady pracy w zespole

## 1. Galezie

| Galaz | Do czego sluzy | Kto zmienia |
|---|---|---|
| `main` | tylko wydane wersje, kazda z tagiem | wylacznie przez Pull Request z `release/*` |
| `develop` | biezaca, dzialajaca wersja calego zespolu | wylacznie przez Pull Request |
| `funkcja/<modul>-<opis>` | jedna mala funkcja | autor galezi |
| `poprawka/<modul>-<opis>` | poprawa bledu | autor galezi |
| `release/<wersja>` | przygotowanie wydania | caly zespol |

Nikt nie wysyla commitow bezposrednio do `main` ani `develop`.

## 2. Rytm pracy ("zeby smoka")

Historia ma wygladac jak rowna pila: kazde zadanie to jeden zab tej samej wielkosci.

```
develop  o-------M-------M-------M------>
          \     / \     / \     /
funkcja    `---o   `---o   `---o
```

Zasady:

- **jedna Issue = jedna galaz = jeden commit = jeden Pull Request**;
- Pull Request scalamy tylko opcja **Create a merge commit** (bez "Squash" i bez "Rebase");
- przed scaleniem galaz musi byc przeniesiona na aktualny `develop` (rebase), zeby zeby sie nie nakladaly;
- po poprawkach z przegladu nie dodajemy nowych commitow, tylko uzupelniamy swoj commit;
- `git push --force-with-lease` wolno uzywac **tylko na wlasnej galezi zadania** przed scaleniem, nigdy na `main` ani `develop`;
- kazda osoba scala swoje zadania na biezaco, a nie wszystkie na koniec.

Rozpoczecie zadania:

```bash
git switch develop
git pull
git switch -c funkcja/flota-schemat
```

Poprawki po przegladzie (nadal jeden commit):

```bash
git add .
git commit --amend            # uzupelnij takze opis commita
git push --force-with-lease
```

Przeniesienie na aktualny `develop` przed scaleniem:

```bash
git fetch
git rebase origin/develop
./mvnw verify
git push --force-with-lease
```

W przycisku "Update branch" na GitHub wybieramy tylko **Update with rebase**.

## 3. Commity

- jezyk polski bez znakow diakrytycznych (`a` zamiast `ą`, `e` zamiast `ę` itd.);
- pierwsza linia: kod zadania, tryb rozkazujacy i konkret, np. `F1: Dodaj schemat bazy i repozytoria floty`;
- po pustej linii **dokladny opis**: co zostalo zmienione, w ktorych klasach, dlaczego, jakie testy i jaka Issue;
- jeden commit obejmuje cale jedno zadanie i nic poza nim, projekt po nim sie kompiluje i testy przechodza;

Wzor opisu:

```
F1: Dodaj schemat bazy i repozytoria floty

Zmiany:
- migracja V202611271000__utworz_schemat_floty.sql: tabele kategoria i samochod
- encje Kategoria i Samochod, enum StatusSamochodu
- repozytoria KategoriaRepository i SamochodRepository

Dlaczego: pozostale zadania floty potrzebuja modelu danych.

Testy: SamochodRepositoryIT (zapis, odczyt, unikalnosc numeru rejestracyjnego).

Zadanie: #9
```

- kazdy commituje **wlasna prace ze swojego konta**:

```bash
git config user.name "TwojLoginGitHub"
git config user.email "twoj-adres-noreply@users.noreply.github.com"
```

## 4. Pull Request

1. Przed otwarciem: galaz przeniesiona na aktualny `develop` i `./mvnw verify` (wszystko zielone).
2. Pull Request zawsze do `develop`, z wypelnionym szablonem.
3. Sprawdzajacy:

| Autor | Sprawdza i zatwierdza |
|---|---|
| RomanFisher | OleksandrPyrlyk |
| Artsiom-Piatnitski | RomanFisher |
| OleksandrPyrlyk | Artsiom-Piatnitski |

4. Autor nie scala wlasnego Pull Requestu bez zatwierdzenia.
5. Scala sie tylko przy zielonym CI i po rozwiazaniu wszystkich uwag.
6. Na Pull Request odpowiadamy mozliwie szybko, zeby nie blokowac autora.

## 5. Co sprawdza osoba zatwierdzajaca

- [ ] zmiana odpowiada zadaniu i nie zawiera rzeczy spoza niego;
- [ ] autor zmienil tylko swoj modul (wspolne pliki tylko po uzgodnieniu);
- [ ] warstwy: Controller bez logiki biznesowej, logika w Service, dostep do danych w Repository;
- [ ] encje nie sa zwracane z Controllera, uzywane sa osobne DTO (rekordy);
- [ ] nazwy klas, metod i zmiennych mowia, co robia; brak zakomentowanego kodu;
- [ ] metody krotkie, bez powielonego kodu;
- [ ] zaleznosci wstrzykiwane przez konstruktor; moduly rozmawiaja tylko przez pakiet `api`;
- [ ] sa testy nowej logiki, w tym przypadki bledne;
- [ ] bledy zwracaja wlasciwy kod HTTP i czytelny komunikat;
- [ ] brak hasel i danych prywatnych w repozytorium.

Komentarz sprawdzajacego powinien byc merytoryczny: co poprawic i dlaczego. Samo "ok" nie wystarcza przy wiekszych zmianach.

## 6. Kiedy zadanie jest skonczone

- kod, testy i opis w Swaggerze sa gotowe;
- `./mvnw verify` przechodzi;
- Pull Request zatwierdzony i scalony;
- przyklad uzytych zasad SOLID dopisany do `docs/solid/<modul>.md` (plik, klasa, dlaczego);
- zrzuty ekranu do dokumentacji zapisane w `docs/zrzuty/<modul>/`.

## 7. Konwencje w kodzie

- nazwy po polsku bez znakow diakrytycznych; przyrostki techniczne po angielsku (`Controller`, `Service`, `Repository`);
- pakiety modulu: `api`, `web`, `serwis`, `repozytorium`, `model`;
- migracje Flyway: `V<rok><miesiac><dzien><godzina><minuta>__opis.sql`, np. `V202611271000__utworz_schemat_floty.sql`;
- scalonej migracji nie wolno zmieniac, dodaje sie nowa;
- testy jednostkowe: `*Test`, integracyjne i funkcjonalne: `*IT`;
- nazwy testow opisuja zachowanie: `nieMoznaZarezerwowacZajetegoSamochodu`.

### Nazwy

| Element | Zasada | Dobrze | Zle |
|---|---|---|---|
| klasa, rekord | rzeczownik, jedna odpowiedzialnosc | `RezerwacjaService` | `Manager`, `Utils` |
| metoda | zaczyna sie od czasownika | `obliczCene`, `pobierzKlienta` | `cena`, `klient2` |
| metoda logiczna | pytanie z odpowiedzia tak/nie | `czyZajety`, `mozeWynajac` | `status`, `flaga` |
| zmienna i parametr | mowi, co zawiera | `dataZwrotu`, `stawkaDobowa` | `d`, `tmp`, `x1` |
| lista | liczba mnoga | `powodyOdmowy` | `lista`, `dane` |
| stala | `WIELKIE_LITERY`, zamiast liczb w kodzie | `MINIMALNY_WIEK` | `21` w warunku |

Bez skrotow i bez slow, ktore po usunieciu polskich znakow maja dwa znaczenia (np. `zadanie` to "zadanie" albo "żądanie": dla zapytania HTTP uzywamy `zapytanie`).

### Komentarze

- najpierw popraw nazwy i wydziel metode, dopiero potem rozwaz komentarz;
- komentarz wyjasnia **dlaczego** albo opisuje kontrakt miedzy modulami, nie powtarza kodu ani nazwy klasy;
- bez zakomentowanego kodu, dziennika zmian i podpisow autorow (od tego jest Git);
- komentarz musi byc aktualny: zmieniasz kod, popraw lub usun komentarz;
- po polsku, bez znakow diakrytycznych.

### SOLID przy przegladzie

| Zasada | Pytanie sprawdzajacego |
|---|---|
| S | czy klasa ma tylko jeden powod do zmiany? |
| O | czy nowy wariant (np. cena, regula) da sie dodac bez zmiany istniejacego kodu? |
| L | czy kazda implementacja interfejsu dziala tam, gdzie oczekiwany jest interfejs? |
| I | czy interfejs nie wymusza metod, ktorych uzytkownik nie potrzebuje? |
| D | czy serwis zalezy od interfejsu i dostaje zaleznosci przez konstruktor? |

## 8. Wydanie

1. `release/1.0.0` z `develop`: tylko poprawki i dokumentacja.
2. Pull Request do `main`, zatwierdzony przez dwie osoby.
3. Tag `v1.0.0` i wydanie na GitHub z plikiem `.jar`.
4. Scalenie `main` z powrotem do `develop`.
