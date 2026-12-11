-- Probni podaci. Lozinka za naloge u ovoj skripti: Test1234.
SET @probni_hash = '$2a$12$4rhNfcudITi/wIh1u4WoZe02QPP.7ZudbeeV8wTQgQyYmipCzM8d2';

INSERT INTO Veterinar (idVeterinar, ime, prezime, brojLicence, telefon, email, lozinkaHash) VALUES
    (1, 'Marko', 'Nenadović', 'TEST-VET-001', NULL, 'markonenadovic2005@gmail.com', @probni_hash),
    (2, 'Ana', 'Jovanović', 'TEST-VET-002', NULL, 'ana@example.test', @probni_hash),
    (3, 'Ivan', 'Petrović', 'TEST-VET-003', NULL, 'ivan@example.test', @probni_hash);

INSERT INTO VrstaZivotinje (idVrsta, naziv) VALUES
    (1, 'Pas'), (2, 'Mačka'), (3, 'Zec');

INSERT INTO Zivotinja (idZivotinja, ime, godRodjenja, pol, brojMikrocipa, rasa, idVrsta) VALUES
    (1, 'Maks', 2020, 'мужјак', 'TEST-CHIP-001', 'Labrador', 1),
    (2, 'Luna', 2022, 'женка', 'TEST-CHIP-002', NULL, 2),
    (3, 'Pufi', NULL, 'непознат', NULL, NULL, 3);

INSERT INTO StrucnaKvalifikacija (idKvalifikacija, naziv, opis) VALUES
    (1, 'Hirurgija', 'Hirurgija malih životinja'),
    (2, 'Dijagnostika', 'Laboratorijska i ultrazvučna dijagnostika'),
    (3, 'Stomatologija', NULL);

INSERT INTO KvalifikacijaVeterinara (idVeterinar, idKvalifikacija, datumSticanja) VALUES
    (1, 1, '2021-06-15'), (1, 2, '2023-09-01'), (2, 2, '2022-04-20');

INSERT INTO VeterinarskaUsluga (idUsluga, naziv, opis, cena) VALUES
    (1, 'Klinički pregled', 'Opšti pregled životinje', 1800.00),
    (2, 'Vakcinacija', NULL, 2500.00),
    (3, 'Ultrazvuk', NULL, 3200.00);

INSERT INTO IzvestajOPregledu
    (idIzvestaj, datumPregleda, razlogDolaska, dijagnoza, imePrezimeVlasnika, telefonVlasnika, idVeterinar, idZivotinja)
VALUES
    (1, CURRENT_TIMESTAMP - INTERVAL 14 DAY, 'Redovna vakcinacija', NULL, 'Milica Ilić', '0600000001', 1, 1),
    (2, CURRENT_TIMESTAMP - INTERVAL 7 DAY, 'Kontrola apetita', 'Bez odstupanja', 'Vuk Simić', '0600000002', 2, 2),
    (3, CURRENT_TIMESTAMP - INTERVAL 1 DAY, 'Savetovanje', NULL, 'Jelena Jović', '0600000003', 1, 3);

INSERT INTO StavkaIzvestaja (idIzvestaj, rb, napomena, idUsluga) VALUES
    (1, 1, NULL, 1), (1, 2, NULL, 2), (2, 1, NULL, 1), (2, 2, 'Kontrolni snimak', 3);
