-- baza pilnuje, aby dwie rownolegle rezerwacje nie zajely tego samego samochodu
CREATE EXTENSION IF NOT EXISTS btree_gist;

-- daterange nie zawiera dnia koncowego, wiec w dniu zwrotu mozna wydac samochod kolejnemu klientowi
ALTER TABLE wypozyczenia.wypozyczenie
    ADD CONSTRAINT ex_wypozyczenie_nakladanie
    EXCLUDE USING gist (samochod_id WITH =, daterange(data_od, data_do) WITH &&)
    WHERE (status IN ('REZERWACJA', 'WYDANE'));
