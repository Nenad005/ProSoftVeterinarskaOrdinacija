-- Pokrenuti posle 01_schema.sql, pre bilo kakvog unosa podataka.
USE veterinarska_ordinacija;
SET NAMES utf8mb4;

DELIMITER $$

-- CHECK nad AUTO_INCREMENT kolonom nije podrzan u MySQL-u.
-- AFTER INSERT vidi stvarno generisani ID (za razliku od BEFORE INSERT).
CREATE TRIGGER veterinar_ai AFTER INSERT ON Veterinar FOR EACH ROW
BEGIN
    IF NEW.idVeterinar <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID veterinara mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER veterinar_bu BEFORE UPDATE ON Veterinar FOR EACH ROW
BEGIN
    IF NEW.idVeterinar <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID veterinara mora biti pozitivan.';
    END IF;
END$$

CREATE TRIGGER usluga_ai AFTER INSERT ON VeterinarskaUsluga FOR EACH ROW
BEGIN
    IF NEW.idUsluga <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID usluge mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER usluga_bu BEFORE UPDATE ON VeterinarskaUsluga FOR EACH ROW
BEGIN
    IF NEW.idUsluga <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID usluge mora biti pozitivan.';
    END IF;
END$$

CREATE TRIGGER vrsta_ai AFTER INSERT ON VrstaZivotinje FOR EACH ROW
BEGIN
    IF NEW.idVrsta <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID vrste mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER vrsta_bu BEFORE UPDATE ON VrstaZivotinje FOR EACH ROW
BEGIN
    IF NEW.idVrsta <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID vrste mora biti pozitivan.';
    END IF;
END$$

CREATE TRIGGER kvalifikacija_ai AFTER INSERT ON StrucnaKvalifikacija FOR EACH ROW
BEGIN
    IF NEW.idKvalifikacija <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID kvalifikacije mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER kvalifikacija_bu BEFORE UPDATE ON StrucnaKvalifikacija FOR EACH ROW
BEGIN
    IF NEW.idKvalifikacija <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID kvalifikacije mora biti pozitivan.';
    END IF;
END$$

CREATE TRIGGER zivotinja_ai AFTER INSERT ON Zivotinja FOR EACH ROW
BEGIN
    IF NEW.idZivotinja <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID zivotinje mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER zivotinja_bi BEFORE INSERT ON Zivotinja FOR EACH ROW
BEGIN
    IF NEW.godRodjenja > YEAR(CURRENT_DATE()) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Godina rodjenja ne sme biti u buducnosti.';
    END IF;
END$$
CREATE TRIGGER zivotinja_bu BEFORE UPDATE ON Zivotinja FOR EACH ROW
BEGIN
    IF NEW.idZivotinja <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID zivotinje mora biti pozitivan.';
    END IF;
    IF NEW.godRodjenja > YEAR(CURRENT_DATE()) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Godina rodjenja ne sme biti u buducnosti.';
    END IF;
    -- Provera i sa druge strane veze: izmena godine ne sme pokvariti izvestaje.
    IF NEW.godRodjenja IS NOT NULL AND EXISTS (
        SELECT 1 FROM IzvestajOPregledu
        WHERE idZivotinja = OLD.idZivotinja
          AND YEAR(datumPregleda) < NEW.godRodjenja
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Postoji pregled pre nove godine rodjenja.';
    END IF;
END$$

CREATE TRIGGER izvestaj_ai AFTER INSERT ON IzvestajOPregledu FOR EACH ROW
BEGIN
    IF NEW.idIzvestaj <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID izvestaja mora biti pozitivan.';
    END IF;
END$$
CREATE TRIGGER izvestaj_bi BEFORE INSERT ON IzvestajOPregledu FOR EACH ROW
BEGIN
    DECLARE godina INT;
    -- Deljena brava sprecava paralelnu promenu godine rodjenja tokom unosa.
    SELECT godRodjenja INTO godina FROM Zivotinja
    WHERE idZivotinja = NEW.idZivotinja FOR SHARE;
    IF NEW.datumPregleda > CURRENT_TIMESTAMP() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Datum pregleda ne sme biti u buducnosti.';
    END IF;
    IF YEAR(NEW.datumPregleda) < godina THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pregled ne sme prethoditi godini rodjenja.';
    END IF;
    -- Novi izvestaj jos nema stavke. Rucno prosledjena ukupna cena se ignorise.
    SET NEW.ukupnaCena = 0;
END$$
CREATE TRIGGER izvestaj_bu BEFORE UPDATE ON IzvestajOPregledu FOR EACH ROW
BEGIN
    DECLARE godina INT;
    IF NEW.idIzvestaj <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'ID izvestaja mora biti pozitivan.';
    END IF;
    IF NOT (NEW.datumPregleda <=> OLD.datumPregleda)
       OR NEW.idZivotinja <> OLD.idZivotinja THEN
        SELECT godRodjenja INTO godina FROM Zivotinja
        WHERE idZivotinja = NEW.idZivotinja FOR SHARE;
        IF NEW.datumPregleda > CURRENT_TIMESTAMP() THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Datum pregleda ne sme biti u buducnosti.';
        END IF;
        IF YEAR(NEW.datumPregleda) < godina THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pregled ne sme prethoditi godini rodjenja.';
        END IF;
    END IF;
    -- Uvek izvedeno iz stavki, nikada iz vrednosti poslate iz aplikacije.
    -- OLD ID je potreban jer se ON UPDATE CASCADE izvrsava nakon ovog triggera.
    SET NEW.ukupnaCena = (
        SELECT COALESCE(SUM(cena), 0)
        FROM StavkaIzvestaja WHERE idIzvestaj = OLD.idIzvestaj
    );
END$$

CREATE TRIGGER stavka_bi BEFORE INSERT ON StavkaIzvestaja FOR EACH ROW
BEGIN
    DECLARE roditelj INT;
    DECLARE cenaUsluge DECIMAL(12,2);
    -- Serijalizacija izmena stavki istog izvestaja.
    SELECT idIzvestaj INTO roditelj FROM IzvestajOPregledu
    WHERE idIzvestaj = NEW.idIzvestaj FOR UPDATE;
    SELECT cena INTO cenaUsluge FROM VeterinarskaUsluga
    WHERE idUsluga = NEW.idUsluga FOR SHARE;
    IF cenaUsluge IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Izabrana usluga ne postoji.';
    END IF;
    SET NEW.cena = cenaUsluge;
END$$
CREATE TRIGGER stavka_bu BEFORE UPDATE ON StavkaIzvestaja FOR EACH ROW
BEGIN
    DECLARE roditelj INT;
    SELECT idIzvestaj INTO roditelj FROM IzvestajOPregledu
    WHERE idIzvestaj = OLD.idIzvestaj FOR UPDATE;
    IF NEW.idUsluga <> OLD.idUsluga THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Za promenu usluge obrisi stavku pa unesi novu.';
    END IF;
    IF NEW.cena <> OLD.cena THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cena postojece stavke ne sme da se menja.';
    END IF;
    -- Pocetna verzija ne dozvoljava premestanje stavke u drugi izvestaj.
    -- Kaskadna promena ID-a roditelja ne aktivira ovaj trigger u MySQL-u.
    IF NEW.idIzvestaj <> OLD.idIzvestaj THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Za promenu izvestaja obrisi stavku pa unesi novu.';
    END IF;
END$$
CREATE TRIGGER stavka_bd BEFORE DELETE ON StavkaIzvestaja FOR EACH ROW
BEGIN
    DECLARE roditelj INT;
    SELECT idIzvestaj INTO roditelj FROM IzvestajOPregledu
    WHERE idIzvestaj = OLD.idIzvestaj FOR UPDATE;
END$$
CREATE TRIGGER stavka_ai AFTER INSERT ON StavkaIzvestaja FOR EACH ROW
BEGIN
    UPDATE IzvestajOPregledu SET ukupnaCena = ukupnaCena
    WHERE idIzvestaj = NEW.idIzvestaj;
END$$
CREATE TRIGGER stavka_au AFTER UPDATE ON StavkaIzvestaja FOR EACH ROW
BEGIN
    UPDATE IzvestajOPregledu SET ukupnaCena = ukupnaCena
    WHERE idIzvestaj = NEW.idIzvestaj;
END$$
CREATE TRIGGER stavka_ad AFTER DELETE ON StavkaIzvestaja FOR EACH ROW
BEGIN
    UPDATE IzvestajOPregledu SET ukupnaCena = ukupnaCena
    WHERE idIzvestaj = OLD.idIzvestaj;
END$$

CREATE TRIGGER kv_bi BEFORE INSERT ON KvalifikacijaVeterinara FOR EACH ROW
BEGIN
    IF NEW.datumSticanja > CURRENT_DATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Datum sticanja ne sme biti u buducnosti.';
    END IF;
END$$
CREATE TRIGGER kv_bu BEFORE UPDATE ON KvalifikacijaVeterinara FOR EACH ROW
BEGIN
    IF NEW.datumSticanja > CURRENT_DATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Datum sticanja ne sme biti u buducnosti.';
    END IF;
END$$

DELIMITER ;
