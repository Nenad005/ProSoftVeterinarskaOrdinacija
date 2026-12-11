package rs.fon.veterinarska.server.so.veterinar;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOObrisiVeterinara extends AbstractSO {

    public SOObrisiVeterinara(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        if (!(object instanceof Veterinar veterinar) || object.getClass() != Veterinar.class
                || veterinar.getIdVeterinar() == null || veterinar.getIdVeterinar() <= 0) {
            throw new IllegalArgumentException("Izaberite veterinara.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        try {
            if (!db.rowDelete(object)) {
                throw new IllegalArgumentException("Veterinar nije pronađen.");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Veterinar ima povezane izveštaje ili kvalifikacije.", ex);
        }
    }
}
