package rs.fon.veterinarska.server.so.veterinar;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
import rs.fon.veterinarska.common.domain.KvalifikacijaVeterinara;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiVeterinara extends AbstractUnesi<Veterinar> {
    public SOUnesiVeterinara(DBConnectionFactory dbFactory) {
        super(dbFactory, Veterinar.class);
    }

    @Override
    protected Veterinar unesi(Veterinar veterinar) throws SQLException {
        String hash = hashirajLozinku(veterinar.getLozinkaHash());
        Veterinar novi = new Veterinar(null, veterinar.getIme(), veterinar.getPrezime(),
            veterinar.getBrojLicence(), veterinar.getTelefon(), veterinar.getEmail(), hash);
        int id = db.rowInsertAndGetId(novi);
        Veterinar kljuc = new Veterinar(id, null, null, null, null, null, null);
        if (veterinar.getKvalifikacije() != null) {
            for (KvalifikacijaVeterinara veza : veterinar.getKvalifikacije()) {
                if (veza == null || veza.getKvalifikacija() == null || veza.getKvalifikacija().getIdKvalifikacija() == null) {
                    throw new IllegalArgumentException("Izaberite stručnu kvalifikaciju.");
                }
                if (!db.rowInsert(new KvalifikacijaVeterinara(kljuc, veza.getKvalifikacija(), veza.getDatumSticanja()))) {
                    throw new SQLException("Kvalifikacija veterinara nije uneta.");
                }
            }
        }
        return kljuc;
    }

    static String hashirajLozinku(String lozinka) {
        if (lozinka == null || lozinka.isBlank()
                || lozinka.getBytes(StandardCharsets.UTF_8).length > 72
                || lozinka.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Unesite lozinku do 72 bajta, bez nultog znaka.");
        }
        return BCrypt.hashpw(lozinka, BCrypt.gensalt(12));
    }
}
