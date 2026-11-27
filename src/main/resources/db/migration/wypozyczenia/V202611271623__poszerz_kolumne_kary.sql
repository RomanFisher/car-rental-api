-- kara rosnie z kazdym dniem spoznienia i nie moze zablokowac zwrotu przez przepelnienie kolumny
ALTER TABLE wypozyczenia.wypozyczenie ALTER COLUMN kara TYPE NUMERIC(19, 2);
