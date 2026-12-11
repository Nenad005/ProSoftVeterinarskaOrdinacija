package rs.fon.veterinarska.server.so.izvestaj;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.IzvestajOPregledu;
import rs.fon.veterinarska.common.domain.StavkaIzvestaja;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;
import rs.fon.veterinarska.common.domain.Zivotinja;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuIzvestajaOPregledu extends AbstractSO {

    private ArrayList<IzvestajOPregledu> result;

    public SOVratiListuIzvestajaOPregledu(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
        if (object != null && object.getClass() != IzvestajOPregledu.class
                && object.getClass() != Veterinar.class && object.getClass() != Zivotinja.class
                && object.getClass() != VeterinarskaUsluga.class) {
            throw new IllegalArgumentException("Neispravan kriterijum pretrage izveštaja.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        IzvestajOPregledu kriterijum = switch (object) {
            case IzvestajOPregledu izvestaj -> izvestaj;
            case Veterinar veterinar -> new IzvestajOPregledu(null, null, null, null, null, null,
                    null, null, null, null, veterinar, null);
            case Zivotinja zivotinja -> new IzvestajOPregledu(null, null, null, null, null, null,
                    null, null, null, null, null, zivotinja);
            case null, default -> new IzvestajOPregledu();
        };
        ArrayList<IzvestajOPregledu> izvestaji = new ArrayList<>();
        for (IAbstractDomainObject red : db.rowSelect(kriterijum)) {
            izvestaji.add((IzvestajOPregledu) red);
        }
        if (object instanceof VeterinarskaUsluga usluga) {
            Set<Integer> idIzvestaja = pronadjiIzvestajePoUsluzi(usluga);
            izvestaji.removeIf(izvestaj -> !idIzvestaja.contains(izvestaj.getIdIzvestaj()));
        }
        result = izvestaji;
    }

    private Set<Integer> pronadjiIzvestajePoUsluzi(VeterinarskaUsluga kriterijum) throws SQLException {
        Set<Integer> idUsluga = new HashSet<>();
        for (IAbstractDomainObject red : db.rowSelect(kriterijum)) {
            idUsluga.add(((VeterinarskaUsluga) red).getIdUsluga());
        }
        Set<Integer> idIzvestaja = new HashSet<>();
        if (!idUsluga.isEmpty()) {
            for (IAbstractDomainObject red : db.rowSelect(new StavkaIzvestaja())) {
                StavkaIzvestaja stavka = (StavkaIzvestaja) red;
                if (idUsluga.contains(stavka.getUsluga().getIdUsluga())) {
                    idIzvestaja.add(stavka.getIzvestaj().getIdIzvestaj());
                }
            }
        }
        return idIzvestaja;
    }

    public ArrayList<IzvestajOPregledu> getResult() {
        return result;
    }
}
