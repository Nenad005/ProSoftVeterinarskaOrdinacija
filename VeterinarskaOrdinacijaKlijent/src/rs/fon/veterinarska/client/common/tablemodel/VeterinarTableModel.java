package rs.fon.veterinarska.client.common.tablemodel;

import java.util.List;
import rs.fon.veterinarska.common.domain.Veterinar;

public class VeterinarTableModel extends ModelTabele<Veterinar> {
    public VeterinarTableModel() {
        super(List.of(
            new Kolona<>("ID", Integer.class, Veterinar::getIdVeterinar),
            new Kolona<>("Ime", String.class, Veterinar::getIme),
            new Kolona<>("Prezime", String.class, Veterinar::getPrezime),
            new Kolona<>("Broj licence", String.class, Veterinar::getBrojLicence),
            new Kolona<>("Telefon", String.class, Veterinar::getTelefon),
            new Kolona<>("Email", String.class, Veterinar::getEmail)
        ));
    }
}
