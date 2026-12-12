package rs.fon.veterinarska.client.common.tablemodel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import rs.fon.veterinarska.common.domain.IzvestajOPregledu;

public class IzvestajOPregleduTableModel extends ModelTabele<IzvestajOPregledu> {
    public IzvestajOPregleduTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, IzvestajOPregledu::getIdIzvestaj),
            new Kolona<>("Datum pregleda", LocalDateTime.class, IzvestajOPregledu::getDatumPregleda),
            new Kolona<>("Razlog dolaska", String.class, IzvestajOPregledu::getRazlogDolaska),
            new Kolona<>("Vlasnik", String.class, IzvestajOPregledu::getImePrezimeVlasnika),
            new Kolona<>("ID veterinara", Integer.class,
                    izvestaj -> izvestaj.getVeterinar() == null ? null : izvestaj.getVeterinar().getIdVeterinar()),
            new Kolona<>("ID životinje", Integer.class,
                    izvestaj -> izvestaj.getZivotinja() == null ? null : izvestaj.getZivotinja().getIdZivotinja()),
            new Kolona<>("Ukupna cena", BigDecimal.class, IzvestajOPregledu::getUkupnaCena)
        ));
    }
}
