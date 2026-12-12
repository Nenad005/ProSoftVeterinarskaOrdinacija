package rs.fon.veterinarska.client.common.tablemodel;

import java.math.BigDecimal;
import java.util.List;
import rs.fon.veterinarska.common.domain.StavkaIzvestaja;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;

public class StavkaIzvestajaTableModel extends ModelTabele<StavkaIzvestaja> {
    public StavkaIzvestajaTableModel() {
        super(List.of(
            new Kolona<>("Redni broj", Integer.class, StavkaIzvestaja::getRb),
            new Kolona<>("Usluga", VeterinarskaUsluga.class, StavkaIzvestaja::getUsluga),
            new Kolona<>("Napomena", String.class, StavkaIzvestaja::getNapomena),
            new Kolona<>("Cena stavke", BigDecimal.class, StavkaIzvestaja::getCena)
        ));
    }
}
