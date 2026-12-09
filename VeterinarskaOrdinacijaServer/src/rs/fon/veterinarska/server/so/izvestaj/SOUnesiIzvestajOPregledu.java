package rs.fon.veterinarska.server.so.izvestaj;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.IzvestajOPregledu;
import rs.fon.veterinarska.common.domain.StavkaIzvestaja;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiIzvestajOPregledu extends AbstractUnesi<IzvestajOPregledu> {
    public SOUnesiIzvestajOPregledu(DBConnectionFactory dbFactory) {
        super(dbFactory, IzvestajOPregledu.class);
    }

    @Override
    protected IzvestajOPregledu unesi(IzvestajOPregledu izvestaj) throws SQLException {
        if (izvestaj.getVeterinar() == null || izvestaj.getVeterinar().getIdVeterinar() == null
                || izvestaj.getZivotinja() == null || izvestaj.getZivotinja().getIdZivotinja() == null) {
            throw new IllegalArgumentException("Izaberite veterinara i životinju.");
        }
        int id = db.rowInsertAndGetId(izvestaj);
        IzvestajOPregledu kljuc = new IzvestajOPregledu(id, null, null, null, null, null, null, null, null, null, null, null);
        if (izvestaj.getStavke() != null) {
            int redniBroj = 1;
            for (StavkaIzvestaja stavka : izvestaj.getStavke()) {
                if (stavka == null || stavka.getUsluga() == null || stavka.getUsluga().getIdUsluga() == null) {
                    throw new IllegalArgumentException("Svaka stavka mora imati izabranu uslugu.");
                }
                if (!db.rowInsert(new StavkaIzvestaja(kljuc, redniBroj++, stavka.getNapomena(), null, stavka.getUsluga()))) {
                    throw new SQLException("Stavka izveštaja nije uneta.");
                }
            }
        }
        return kljuc;
    }
}
