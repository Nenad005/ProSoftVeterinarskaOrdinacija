package rs.fon.veterinarska.server.so.veterinar;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.KvalifikacijaVeterinara;
import rs.fon.veterinarska.common.domain.StrucnaKvalifikacija;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuVeterinara extends AbstractSO {

    private ArrayList<Veterinar> result;

    public SOVratiListuVeterinara(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
        if (object != null && object.getClass() != Veterinar.class
                && object.getClass() != StrucnaKvalifikacija.class) {
            throw new IllegalArgumentException("Neispravan kriterijum pretrage veterinara.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        ArrayList<Veterinar> veterinari = new ArrayList<>();
        IAbstractDomainObject kriterijum = object instanceof Veterinar ? object : new Veterinar();
        for (IAbstractDomainObject red : db.rowSelect(kriterijum)) {
            veterinari.add((Veterinar) red);
        }
        if (object instanceof StrucnaKvalifikacija kvalifikacija) {
            Set<Integer> idVeterinara = pronadjiVeterinarePoKvalifikaciji(kvalifikacija);
            veterinari.removeIf(veterinar -> !idVeterinara.contains(veterinar.getIdVeterinar()));
        }
        result = veterinari;
    }

    private Set<Integer> pronadjiVeterinarePoKvalifikaciji(StrucnaKvalifikacija kriterijum) throws SQLException {
        Set<Integer> idKvalifikacija = new HashSet<>();
        for (IAbstractDomainObject red : db.rowSelect(kriterijum)) {
            idKvalifikacija.add(((StrucnaKvalifikacija) red).getIdKvalifikacija());
        }
        Set<Integer> idVeterinara = new HashSet<>();
        if (!idKvalifikacija.isEmpty()) {
            for (IAbstractDomainObject red : db.rowSelect(new KvalifikacijaVeterinara())) {
                KvalifikacijaVeterinara veza = (KvalifikacijaVeterinara) red;
                if (idKvalifikacija.contains(veza.getKvalifikacija().getIdKvalifikacija())) {
                    idVeterinara.add(veza.getVeterinar().getIdVeterinar());
                }
            }
        }
        return idVeterinara;
    }

    public ArrayList<Veterinar> getResult() {
        return result;
    }
}
