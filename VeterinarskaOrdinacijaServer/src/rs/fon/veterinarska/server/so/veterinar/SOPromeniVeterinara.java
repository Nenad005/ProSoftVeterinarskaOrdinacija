package rs.fon.veterinarska.server.so.veterinar;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.KvalifikacijaVeterinara;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOPromeniVeterinara extends AbstractSO {

    private Veterinar result;

    public SOPromeniVeterinara(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
        if (!(object instanceof Veterinar veterinar) || object.getClass() != Veterinar.class
                || veterinar.getIdVeterinar() == null || veterinar.getIdVeterinar() <= 0) {
            throw new IllegalArgumentException("Izaberite veterinara.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        Veterinar veterinar = (Veterinar) object;
        String lozinka = veterinar.getLozinkaHash();
        String hash = lozinka == null ? null : SOUnesiVeterinara.hashirajLozinku(lozinka);
        Veterinar izmena = new Veterinar(veterinar.getIdVeterinar(), veterinar.getIme(), veterinar.getPrezime(),
                veterinar.getBrojLicence(), veterinar.getTelefon(), veterinar.getEmail(), hash);
        if (!db.rowUpdate(izmena)) {
            throw new IllegalArgumentException("Veterinar nije pronađen.");
        }
        // Null znači da kvalifikacije nisu poslate; prazna kolekcija uklanja sve veze.
        if (veterinar.getKvalifikacije() != null) {
            promeniKvalifikacije(izmena, veterinar.getKvalifikacije());
        }
        result = (Veterinar) db.rowSelectObject(izmena);
    }

    private void promeniKvalifikacije(Veterinar veterinar, Iterable<KvalifikacijaVeterinara> kvalifikacije)
            throws SQLException {
        Map<Integer, KvalifikacijaVeterinara> noveVeze = new LinkedHashMap<>();
        for (KvalifikacijaVeterinara veza : kvalifikacije) {
            if (veza == null || veza.getKvalifikacija() == null || veza.getKvalifikacija().getIdKvalifikacija() == null
                    || veza.getDatumSticanja() == null) {
                throw new IllegalArgumentException("Izaberite stručnu kvalifikaciju i unesite datum sticanja.");
            }
            int id = veza.getKvalifikacija().getIdKvalifikacija();
            if (noveVeze.putIfAbsent(id, new KvalifikacijaVeterinara(veterinar,
                    veza.getKvalifikacija(), veza.getDatumSticanja())) != null) {
                throw new IllegalArgumentException("Stručna kvalifikacija je izabrana više puta.");
            }
        }

        for (IAbstractDomainObject red : db.rowSelect(new KvalifikacijaVeterinara(veterinar, null, null))) {
            KvalifikacijaVeterinara stara = (KvalifikacijaVeterinara) red;
            KvalifikacijaVeterinara nova = noveVeze.remove(stara.getKvalifikacija().getIdKvalifikacija());
            if (nova == null) {
                if (!db.rowDelete(stara)) {
                    throw new SQLException("Kvalifikacija veterinara nije uklonjena.");
                }
            } else if (!Objects.equals(stara.getDatumSticanja(), nova.getDatumSticanja()) && !db.rowUpdate(nova)) {
                throw new SQLException("Kvalifikacija veterinara nije promenjena.");
            }
        }

        for (KvalifikacijaVeterinara nova : noveVeze.values()) {
            if (!db.rowInsert(nova)) {
                throw new SQLException("Kvalifikacija veterinara nije uneta.");
            }
        }
    }

    public Veterinar getResult() {
        return result;
    }
}
