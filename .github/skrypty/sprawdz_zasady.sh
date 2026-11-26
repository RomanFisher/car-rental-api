#!/usr/bin/env bash
# Sprawdza zasady Pull Requestu: kto jakie pliki zmienia i jak wyglada commit.
# Uzycie: sprawdz_zasady.sh <galaz bazowa> <ostatni commit Pull Requestu>
# Zmienne: AUTOR, WYSYLAJACY, ZDARZENIE, GALAZ_DOCELOWA, GALAZ_ZRODLOWA
set -euo pipefail

readonly BAZA="$1"
readonly CZOLO="$2"
readonly OPIEKUN_PROJEKTU="RomanFisher"
readonly MODULY="flota klienci wypozyczenia"

bledy=()

zglos() {
	bledy+=("$1")
}

modul_autora() {
	case "$1" in
		Artsiom-Piatnitski) echo "flota" ;;
		OleksandrPyrlyk) echo "klienci" ;;
		*) echo "" ;;
	esac
}

# Pakiety "api" sa umowa miedzy modulami, dlatego naleza do czesci wspolnej.
modul_pliku() {
	local plik="$1" modul
	for modul in $MODULY; do
		case "$plik" in
			src/main/java/pl/wypozyczalnia/$modul/api/* | src/test/java/pl/wypozyczalnia/$modul/api/*)
				echo "wspolne"
				return
				;;
			src/main/java/pl/wypozyczalnia/$modul/* | src/test/java/pl/wypozyczalnia/$modul/* | \
				src/main/resources/db/migration/$modul/* | src/test/resources/$modul/* | \
				docs/solid/$modul.md | docs/zrzuty/$modul/*)
				echo "$modul"
				return
				;;
		esac
	done
	echo "wspolne"
}

sprawdz_pliki() {
	local modul plik wlasciciel
	# opiekun projektu odpowiada za calosc, wiec moze zmieniac wszystkie pliki
	if [[ "$AUTOR" == "$OPIEKUN_PROJEKTU" ]]; then
		return
	fi

	modul="$(modul_autora "$AUTOR")"
	if [[ -z "$modul" ]]; then
		zglos "Autor $AUTOR nie nalezy do zespolu."
		return
	fi

	# --no-renames: przeniesienie pliku liczy sie jako zmiana starej i nowej sciezki
	while IFS= read -r plik; do
		wlasciciel="$(modul_pliku "$plik")"
		if [[ "$wlasciciel" != "$modul" ]]; then
			zglos "$plik: czesc '$wlasciciel', autor $AUTOR zmienia tylko modul '$modul'."
		fi
	done < <(git -c core.quotepath=off diff --name-only --no-renames "$BAZA...$CZOLO")
}

sprawdz_commit() {
	local liczba tytul tresc
	liczba="$(git rev-list --count "$BAZA..$CZOLO")"
	if [[ "$liczba" -ne 1 ]]; then
		zglos "Pull Request ma commitow: $liczba, powinien miec jeden (git commit --amend)."
		return
	fi

	tytul="$(git log -1 --format=%s "$CZOLO")"
	tresc="$(git log -1 --format=%b "$CZOLO")"
	[[ "$tytul" =~ ^[A-Z][0-9]+:\ .+ ]] || zglos "Pierwsza linia commita ma zaczynac sie od kodu zadania, np. 'F1: ...'."
	[[ "$tresc" =~ Zadanie:\ \#[0-9]+ ]] || zglos "Opis commita ma zawierac numer Issue: 'Zadanie: #N'."
}

# Wydanie (do main) i scalenie main z powrotem do develop maja wiele commitow i wiele modulow.
if [[ "$GALAZ_DOCELOWA" == "main" || "$GALAZ_ZRODLOWA" == "main" ]]; then
	echo "Wydanie lub scalenie main: zasady zadan nie dotycza."
	exit 0
fi

# Tylko zdarzenie "synchronize" mowi, kto wyslal nowe commity. Przy otwarciu Pull Requestu
# GitHub podaje osobe, ktora go otworzyla, wiec tej reguly nie da sie wtedy sprawdzic.
if [[ "$ZDARZENIE" == "synchronize" && "$WYSYLAJACY" != "$AUTOR" ]]; then
	zglos "Zmiany w galezi wysyla tylko autor Pull Requestu ($AUTOR), a nie $WYSYLAJACY."
fi
sprawdz_pliki
sprawdz_commit

if [[ ${#bledy[@]} -gt 0 ]]; then
	printf '::error::%s\n' "${bledy[@]}"
	exit 1
fi
echo "Zasady zespolu spelnione."
