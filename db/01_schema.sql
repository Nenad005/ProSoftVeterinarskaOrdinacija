-- MySQL 8.0.16+; pokrenuti prvi, na novoj/praznoj bazi.
-- Naziv baze mozes promeniti ovde i u 02_triggers.sql.
CREATE DATABASE IF NOT EXISTS veterinarska_ordinacija
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_ci;

USE veterinarska_ordinacija;
SET NAMES utf8mb4;

-- Duzine stringova i preciznost novcanih iznosa su implementacioni izbor.
-- AUTO_INCREMENT identifikatori se izostavljaju prilikom INSERT-a.
CREATE TABLE Veterinar (
    idVeterinar INT NOT NULL AUTO_INCREMENT,
    ime VARCHAR(100) NOT NULL,
    prezime VARCHAR(100) NOT NULL,
    brojLicence VARCHAR(100) NOT NULL,
    telefon VARCHAR(50) NULL,
    email VARCHAR(254) NOT NULL,
    lozinkaHash VARCHAR(255) NOT NULL,
    PRIMARY KEY (idVeterinar),
    CONSTRAINT uq_veterinar_licenca UNIQUE (brojLicence),
    CONSTRAINT uq_veterinar_email UNIQUE (email),
    CONSTRAINT ck_veterinar_ime CHECK (CHAR_LENGTH(TRIM(ime)) > 0),
    CONSTRAINT ck_veterinar_prezime CHECK (CHAR_LENGTH(TRIM(prezime)) > 0),
    CONSTRAINT ck_veterinar_licenca CHECK (CHAR_LENGTH(TRIM(brojLicence)) > 0),
    -- Osnovna provera formata; detaljnu validaciju radi Java aplikacija.
    CONSTRAINT ck_veterinar_email CHECK (
        REGEXP_LIKE(email, '^[^[:space:]@]+@[^[:space:]@]+[.][^[:space:]@]+$')
    ),
    CONSTRAINT ck_veterinar_hash CHECK (CHAR_LENGTH(TRIM(lozinkaHash)) > 0)
) ENGINE = InnoDB;

CREATE TABLE VeterinarskaUsluga (
    idUsluga INT NOT NULL AUTO_INCREMENT,
    naziv VARCHAR(200) NOT NULL,
    opis TEXT NULL,
    cena DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (idUsluga),
    CONSTRAINT uq_usluga_naziv UNIQUE (naziv),
    CONSTRAINT ck_usluga_naziv CHECK (CHAR_LENGTH(TRIM(naziv)) > 0),
    CONSTRAINT ck_usluga_cena CHECK (cena >= 0)
) ENGINE = InnoDB;

CREATE TABLE VrstaZivotinje (
    idVrsta INT NOT NULL AUTO_INCREMENT,
    naziv VARCHAR(200) NOT NULL,
    napomene TEXT NULL,
    PRIMARY KEY (idVrsta),
    CONSTRAINT uq_vrsta_naziv UNIQUE (naziv),
    CONSTRAINT ck_vrsta_naziv CHECK (CHAR_LENGTH(TRIM(naziv)) > 0)
) ENGINE = InnoDB;

CREATE TABLE StrucnaKvalifikacija (
    idKvalifikacija INT NOT NULL AUTO_INCREMENT,
    naziv VARCHAR(200) NOT NULL,
    opis TEXT NULL,
    PRIMARY KEY (idKvalifikacija),
    CONSTRAINT uq_kvalifikacija_naziv UNIQUE (naziv),
    CONSTRAINT ck_kvalifikacija_naziv CHECK (CHAR_LENGTH(TRIM(naziv)) > 0)
) ENGINE = InnoDB;

CREATE TABLE Zivotinja (
    idZivotinja INT NOT NULL AUTO_INCREMENT,
    ime VARCHAR(100) NOT NULL,
    godRodjenja INT NULL,
    pol VARCHAR(20) NOT NULL,
    brojMikrocipa VARCHAR(100) NULL,
    rasa VARCHAR(100) NULL,
    idVrsta INT NOT NULL,
    PRIMARY KEY (idZivotinja),
    CONSTRAINT uq_zivotinja_mikrocip UNIQUE (brojMikrocipa),
    CONSTRAINT ck_zivotinja_ime CHECK (CHAR_LENGTH(TRIM(ime)) > 0),
    CONSTRAINT ck_zivotinja_godina CHECK (godRodjenja IS NULL OR godRodjenja BETWEEN 1900 AND 9999),
    CONSTRAINT ck_zivotinja_pol CHECK (pol IN ('мужјак', 'женка', 'непознат')),
    CONSTRAINT ck_zivotinja_mikrocip CHECK (brojMikrocipa IS NULL OR CHAR_LENGTH(TRIM(brojMikrocipa)) > 0),
    CONSTRAINT fk_zivotinja_vrsta FOREIGN KEY (idVrsta)
        REFERENCES VrstaZivotinje (idVrsta)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE IzvestajOPregledu (
    idIzvestaj INT NOT NULL AUTO_INCREMENT,
    datumPregleda DATETIME NOT NULL,
    razlogDolaska TEXT NOT NULL,
    anamneza TEXT NULL,
    dijagnoza TEXT NULL,
    terapija TEXT NULL,
    imePrezimeVlasnika VARCHAR(200) NOT NULL,
    telefonVlasnika VARCHAR(50) NOT NULL,
    napomena TEXT NULL,
    ukupnaCena DECIMAL(14,2) NOT NULL DEFAULT 0,
    idVeterinar INT NOT NULL,
    idZivotinja INT NOT NULL,
    PRIMARY KEY (idIzvestaj),
    INDEX ix_izvestaj_datum (datumPregleda),
    CONSTRAINT ck_izvestaj_razlog CHECK (CHAR_LENGTH(TRIM(razlogDolaska)) > 0),
    CONSTRAINT ck_izvestaj_vlasnik CHECK (CHAR_LENGTH(TRIM(imePrezimeVlasnika)) > 0),
    CONSTRAINT ck_izvestaj_telefon CHECK (CHAR_LENGTH(TRIM(telefonVlasnika)) > 0),
    CONSTRAINT ck_izvestaj_cena CHECK (ukupnaCena >= 0),
    CONSTRAINT fk_izvestaj_veterinar FOREIGN KEY (idVeterinar)
        REFERENCES Veterinar (idVeterinar)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_izvestaj_zivotinja FOREIGN KEY (idZivotinja)
        REFERENCES Zivotinja (idZivotinja)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE StavkaIzvestaja (
    idIzvestaj INT NOT NULL,
    rb INT NOT NULL,
    napomena TEXT NULL,
    -- Trigger pri unosu postavlja stvarnu cenu iz sifarnika.
    cena DECIMAL(12,2) NOT NULL DEFAULT 0,
    idUsluga INT NOT NULL,
    PRIMARY KEY (idIzvestaj, rb),
    CONSTRAINT ck_stavka_rb CHECK (rb > 0),
    CONSTRAINT ck_stavka_cena CHECK (cena >= 0),
    CONSTRAINT fk_stavka_izvestaj FOREIGN KEY (idIzvestaj)
        REFERENCES IzvestajOPregledu (idIzvestaj)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_stavka_usluga FOREIGN KEY (idUsluga)
        REFERENCES VeterinarskaUsluga (idUsluga)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE KvalifikacijaVeterinara (
    idVeterinar INT NOT NULL,
    idKvalifikacija INT NOT NULL,
    datumSticanja DATE NOT NULL,
    PRIMARY KEY (idVeterinar, idKvalifikacija),
    CONSTRAINT fk_kv_veterinar FOREIGN KEY (idVeterinar)
        REFERENCES Veterinar (idVeterinar)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_kv_kvalifikacija FOREIGN KEY (idKvalifikacija)
        REFERENCES StrucnaKvalifikacija (idKvalifikacija)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;
