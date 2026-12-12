package rs.fon.veterinarska.client.common.tablemodel;

import java.util.List;
import rs.fon.veterinarska.common.domain.VrstaZivotinje;

public class VrstaZivotinjeTableModel extends ModelTabele<VrstaZivotinje> {
    public VrstaZivotinjeTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, VrstaZivotinje::getIdVrsta),
            new Kolona<>("Naziv", String.class, VrstaZivotinje::getNaziv),
            new Kolona<>("Napomene", String.class, VrstaZivotinje::getNapomene)
        ));
    }
}
