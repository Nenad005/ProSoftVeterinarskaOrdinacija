package rs.fon.veterinarska.client.common.tablemodel;

import java.time.LocalDate;
import java.util.List;
import rs.fon.veterinarska.common.domain.KvalifikacijaVeterinara;
import rs.fon.veterinarska.common.domain.StrucnaKvalifikacija;

public class KvalifikacijaVeterinaraTableModel extends ModelTabele<KvalifikacijaVeterinara> {
    public KvalifikacijaVeterinaraTableModel() {
        super(List.of(
            new Kolona<>("Stručna kvalifikacija", StrucnaKvalifikacija.class, KvalifikacijaVeterinara::getKvalifikacija),
            new Kolona<>("Datum sticanja", LocalDate.class, KvalifikacijaVeterinara::getDatumSticanja)
        ));
    }
}
