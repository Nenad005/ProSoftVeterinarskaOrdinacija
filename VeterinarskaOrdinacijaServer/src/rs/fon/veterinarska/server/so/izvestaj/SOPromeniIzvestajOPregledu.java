package rs.fon.veterinarska.server.so.izvestaj;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.IzvestajOPregledu;
import rs.fon.veterinarska.common.domain.StavkaIzvestaja;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOPromeniIzvestajOPregledu extends AbstractSO {

    private IzvestajOPregledu result;

    public SOPromeniIzvestajOPregledu(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
        if (!(object instanceof IzvestajOPregledu izvestaj) || object.getClass() != IzvestajOPregledu.class
                || izvestaj.getIdIzvestaj() == null || izvestaj.getIdIzvestaj() <= 0) {
            throw new IllegalArgumentException("Izaberite izveštaj o pregledu.");
        }
        if (izvestaj.getVeterinar() == null || izvestaj.getVeterinar().getIdVeterinar() == null
                || izvestaj.getZivotinja() == null || izvestaj.getZivotinja().getIdZivotinja() == null) {
            throw new IllegalArgumentException("Izaberite veterinara i životinju.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        IzvestajOPregledu izvestaj = (IzvestajOPregledu) object;
        if (!db.rowUpdate(izvestaj)) {
            throw new IllegalArgumentException("Izveštaj o pregledu nije pronađen.");
        }
        // Null znači da stavke nisu poslate; prazna kolekcija znači da se brišu sve stavke.
        if (izvestaj.getStavke() != null) {
            promeniStavke(izvestaj);
        }
        result = (IzvestajOPregledu) db.rowSelectObject(izvestaj);
    }

    private void promeniStavke(IzvestajOPregledu izvestaj) throws SQLException {
        Map<Integer, StavkaIzvestaja> stareStavke = new LinkedHashMap<>();
        int poslednjiRb = 0;
        for (IAbstractDomainObject red : db.rowSelect(new StavkaIzvestaja(izvestaj, null, null, null, null))) {
            StavkaIzvestaja stavka = (StavkaIzvestaja) red;
            stareStavke.put(stavka.getRb(), stavka);
            poslednjiRb = Math.max(poslednjiRb, stavka.getRb());
        }

        for (StavkaIzvestaja stavka : izvestaj.getStavke()) {
            if (stavka == null || stavka.getUsluga() == null || stavka.getUsluga().getIdUsluga() == null) {
                throw new IllegalArgumentException("Svaka stavka mora imati izabranu uslugu.");
            }
            Integer rb = stavka.getRb();
            if (rb == null) {
                poslednjiRb = Math.incrementExact(poslednjiRb);
                unesiStavku(izvestaj, poslednjiRb, stavka);
                continue;
            }

            StavkaIzvestaja stara = stareStavke.remove(rb);
            if (stara == null) {
                throw new IllegalArgumentException("Nepoznat ili ponovljen redni broj stavke: " + rb + ".");
            }
            if (!stara.getUsluga().getIdUsluga().equals(stavka.getUsluga().getIdUsluga())) {
                obrisiStavku(stara);
                unesiStavku(izvestaj, rb, stavka);
            } else if (!Objects.equals(stara.getNapomena(), stavka.getNapomena())) {
                StavkaIzvestaja izmena = new StavkaIzvestaja(izvestaj, rb, stavka.getNapomena(),
                        stara.getCena(), stara.getUsluga());
                if (!db.rowUpdate(izmena)) {
                    throw new SQLException("Stavka izveštaja nije promenjena.");
                }
            }
        }

        for (StavkaIzvestaja stara : stareStavke.values()) {
            obrisiStavku(stara);
        }
    }

    private void unesiStavku(IzvestajOPregledu izvestaj, int rb, StavkaIzvestaja stavka) throws SQLException {
        if (!db.rowInsert(new StavkaIzvestaja(izvestaj, rb, stavka.getNapomena(), null, stavka.getUsluga()))) {
            throw new SQLException("Stavka izveštaja nije uneta.");
        }
    }

    private void obrisiStavku(StavkaIzvestaja stavka) throws SQLException {
        if (!db.rowDelete(stavka)) {
            throw new SQLException("Stavka izveštaja nije obrisana.");
        }
    }

    public IzvestajOPregledu getResult() {
        return result;
    }
}
