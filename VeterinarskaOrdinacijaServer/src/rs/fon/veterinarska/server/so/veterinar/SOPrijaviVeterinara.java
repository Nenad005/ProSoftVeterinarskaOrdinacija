package rs.fon.veterinarska.server.so.veterinar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.security.auth.login.FailedLoginException;
import org.mindrot.jbcrypt.BCrypt;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOPrijaviVeterinara extends AbstractSO {

    private final String email;
    private final String lozinka;
    private Veterinar result;

    public SOPrijaviVeterinara(DBConnectionFactory dbFactory, String email, String lozinka) {
        super(dbFactory);
        this.email = email == null ? null : email.trim();
        this.lozinka = lozinka;
    }

    @Override
    protected void validate(IAbstractDomainObject object) throws Exception {
        result = null;
        if (email == null || email.isBlank() || lozinka == null || lozinka.isEmpty()) {
            throw new FailedLoginException("Unesite email i lozinku.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws Exception {
        // Lokalni mapper cita hash bez dodavanja gettera u domensku klasu.
        LoginCriteria criteria = new LoginCriteria(email);
        ArrayList<IAbstractDomainObject> veterinari = db.rowSelect(criteria);
        if (veterinari.isEmpty()) {
            throw new FailedLoginException("Pogrešan email ili lozinka.");
        }
        if (veterinari.size() != 1) {
            throw new SQLException("Pronađeno je više veterinara sa istim emailom.");
        }

        boolean odgovara;
        try {
            if (criteria.lozinkaHash == null || criteria.lozinkaHash.isBlank()) {
                throw new IllegalArgumentException("Hash nedostaje.");
            }
            odgovara = BCrypt.checkpw(lozinka, criteria.lozinkaHash);
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Sačuvani BCrypt hash nije ispravan.", ex);
        }
        if (!odgovara) {
            throw new FailedLoginException("Pogrešan email ili lozinka.");
        }
        result = (Veterinar) veterinari.get(0);
    }

    public Veterinar getResult() {
        return result;
    }

    private static final class LoginCriteria extends Veterinar {
        private String lozinkaHash;

        private LoginCriteria(String email) {
            super(null, null, null, null, null, email, null);
        }

        @Override
        public ArrayList<IAbstractDomainObject> getResults(ResultSet rs) throws SQLException {
            ArrayList<IAbstractDomainObject> veterinari = new ArrayList<>();
            while (rs.next()) {
                Veterinar veterinar = new Veterinar();
                veterinar.populateFromRow(rs);
                lozinkaHash = rs.getString("lozinkaHash");
                veterinari.add(veterinar);
            }
            return veterinari;
        }
    }
}
