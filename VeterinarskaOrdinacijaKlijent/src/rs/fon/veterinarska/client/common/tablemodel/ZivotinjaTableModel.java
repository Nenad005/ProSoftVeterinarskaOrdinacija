package rs.fon.veterinarska.client.common.tablemodel;

import java.util.List;
import rs.fon.veterinarska.common.domain.Pol;
import rs.fon.veterinarska.common.domain.Zivotinja;

public class ZivotinjaTableModel extends ModelTabele<Zivotinja> {
    public ZivotinjaTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, Zivotinja::getIdZivotinja),
            new Kolona<>("Ime", String.class, Zivotinja::getIme),
            new Kolona<>("Godina rođenja", Integer.class, Zivotinja::getGodRodjenja),
            new Kolona<>("Pol", Pol.class, Zivotinja::getPol),
            new Kolona<>("Broj mikročipa", String.class, Zivotinja::getBrojMikrocipa),
            new Kolona<>("Rasa", String.class, Zivotinja::getRasa),
            new Kolona<>("ID vrste", Integer.class,
                    zivotinja -> zivotinja.getVrsta() == null ? null : zivotinja.getVrsta().getIdVrsta())
        ));
    }
}
