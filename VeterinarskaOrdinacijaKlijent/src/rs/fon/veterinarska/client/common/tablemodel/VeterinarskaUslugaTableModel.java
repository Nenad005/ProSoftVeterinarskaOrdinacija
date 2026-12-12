package rs.fon.veterinarska.client.common.tablemodel;

import java.math.BigDecimal;
import java.util.List;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;

public class VeterinarskaUslugaTableModel extends ModelTabele<VeterinarskaUsluga> {
    public VeterinarskaUslugaTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, VeterinarskaUsluga::getIdUsluga),
            new Kolona<>("Naziv", String.class, VeterinarskaUsluga::getNaziv),
            new Kolona<>("Opis", String.class, VeterinarskaUsluga::getOpis),
            new Kolona<>("Cena", BigDecimal.class, VeterinarskaUsluga::getCena)
        ));
    }
}
