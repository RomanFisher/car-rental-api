#!/usr/bin/env bash
# Testy skryptu sprawdz_zasady.sh na tymczasowym repozytorium.
# Uzycie: bash .github/skrypty/test_zasad.sh
set -euo pipefail

SKRYPT="$(cd "$(dirname "$0")" && pwd)/sprawdz_zasady.sh"
REPOZYTORIUM="$(mktemp -d)"
readonly SKRYPT REPOZYTORIUM
trap 'rm -rf -- "$REPOZYTORIUM"' EXIT

readonly OPIEKUN="RomanFisher"
readonly OD_FLOTY="Artsiom-Piatnitski"
readonly OD_KLIENTOW="OleksandrPyrlyk"
readonly PLIK_WSPOLNY="src/main/java/pl/wypozyczalnia/wspolne/Zegar.java"
readonly PLIK_FLOTY="src/main/java/pl/wypozyczalnia/flota/serwis/SamochodService.java"
readonly PLIK_KLIENTOW="src/main/java/pl/wypozyczalnia/klienci/model/Klient.java"
readonly PLIK_WYPOZYCZEN="src/main/java/pl/wypozyczalnia/wypozyczenia/model/Wypozyczenie.java"
readonly DOBRY_TYTUL="F1: Dodaj schemat"
readonly DOBRY_OPIS="Zadanie: #9"

niezgodne=0
numer=0

w_repozytorium() {
	git -C "$REPOZYTORIUM" -c user.name=test -c user.email=test@example.invalid "$@"
}

dopisz() {
	mkdir -p "$REPOZYTORIUM/$(dirname "$1")"
	echo "zmiana" >>"$REPOZYTORIUM/$1"
}

nowa_galaz() {
	numer=$((numer + 1))
	w_repozytorium switch -q -c "przypadek-$numer" baza
}

zatwierdz() {
	w_repozytorium add -A
	w_repozytorium commit -q -m "$1" -m "$2"
}

# oczekuj <przepuszcza|blokuje> <nazwa> <autor> [wysylajacy] [zdarzenie] [galaz docelowa]
oczekuj() {
	local oczekiwane="$1" nazwa="$2" autor="$3"
	local wysylajacy="${4:-$3}" zdarzenie="${5:-synchronize}" cel="${6:-develop}" wynik="przepuszcza"
	(cd "$REPOZYTORIUM" && AUTOR="$autor" WYSYLAJACY="$wysylajacy" ZDARZENIE="$zdarzenie" \
		GALAZ_DOCELOWA="$cel" GALAZ_ZRODLOWA="funkcja/test" bash "$SKRYPT" baza HEAD) >/dev/null 2>&1 || wynik="blokuje"
	if [[ "$wynik" == "$oczekiwane" ]]; then
		echo "OK   $nazwa: $wynik"
	else
		echo "BLAD $nazwa: $wynik, oczekiwano: $oczekiwane"
		niezgodne=$((niezgodne + 1))
	fi
}

# zmiana <plik>: nowa galaz z jednym poprawnie opisanym commitem
zmiana() {
	nowa_galaz
	dopisz "$1"
	zatwierdz "$DOBRY_TYTUL" "$DOBRY_OPIS"
}

w_repozytorium init -q -b baza
dopisz "$PLIK_WSPOLNY"
zatwierdz "start" "start"

zmiana "$PLIK_FLOTY"
oczekuj przepuszcza "autor floty zmienia swoj modul" "$OD_FLOTY"
oczekuj blokuje "autor klientow zmienia cudzy plik" "$OD_KLIENTOW"
oczekuj przepuszcza "opiekun zmienia cudzy modul" "$OPIEKUN"
oczekuj blokuje "autor spoza zespolu" "ktos-obcy"
oczekuj blokuje "nowy commit wyslany przez inna osobe" "$OD_FLOTY" "$OD_KLIENTOW"
oczekuj przepuszcza "przy otwarciu nie wiadomo, kto wyslal commit" "$OD_FLOTY" "$OD_KLIENTOW" opened

zmiana "$PLIK_KLIENTOW"
oczekuj przepuszcza "autor klientow zmienia swoj modul" "$OD_KLIENTOW"

zmiana "$PLIK_WYPOZYCZEN"
oczekuj blokuje "autor floty zmienia modul wypozyczen" "$OD_FLOTY"

zmiana "$PLIK_WSPOLNY"
oczekuj blokuje "autor floty zmienia czesc wspolna" "$OD_FLOTY"

zmiana ".github/workflows/zasady.yml"
oczekuj blokuje "autor floty zmienia sprawdzenie zasad" "$OD_FLOTY"

nowa_galaz
mkdir -p "$REPOZYTORIUM/$(dirname "$PLIK_FLOTY")"
w_repozytorium mv "$PLIK_WSPOLNY" "$PLIK_FLOTY"
zatwierdz "$DOBRY_TYTUL" "$DOBRY_OPIS"
oczekuj blokuje "przeniesienie wspolnego pliku do swojego modulu" "$OD_FLOTY"

zmiana "$PLIK_FLOTY"
dopisz "$PLIK_FLOTY"
zatwierdz "$DOBRY_TYTUL" "$DOBRY_OPIS"
oczekuj blokuje "dwa commity" "$OD_FLOTY"
oczekuj przepuszcza "wydanie do main" "$OD_FLOTY" "$OD_FLOTY" opened main

nowa_galaz
dopisz "$PLIK_FLOTY"
zatwierdz "poprawki" "$DOBRY_OPIS"
oczekuj blokuje "tytul bez kodu zadania" "$OD_FLOTY"

nowa_galaz
dopisz "$PLIK_FLOTY"
zatwierdz "$DOBRY_TYTUL" "Zmiany"
oczekuj blokuje "opis bez numeru Issue" "$OD_FLOTY"

echo "Niezgodnych przypadkow: $niezgodne"
[[ "$niezgodne" -eq 0 ]]
