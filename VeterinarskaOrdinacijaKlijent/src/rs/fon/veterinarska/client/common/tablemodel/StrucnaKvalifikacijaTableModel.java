package rs.fon.veterinarska.client.common.tablemodel;

import java.util.List;
import rs.fon.veterinarska.common.domain.StrucnaKvalifikacija;

public class StrucnaKvalifikacijaTableModel extends ModelTabele<StrucnaKvalifikacija> {
    public StrucnaKvalifikacijaTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, StrucnaKvalifikacija::getIdKvalifikacija),
            new Kolona<>("Naziv", String.class, StrucnaKvalifikacija::getNaziv),
            new Kolona<>("Opis", String.class, StrucnaKvalifikacija::getOpis)
        ));
    }
}
