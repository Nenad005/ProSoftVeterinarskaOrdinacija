package rs.fon.veterinarska.server.so.veterinar;

import java.sql.SQLException;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOPretraziVeterinara extends AbstractSO {

    private Veterinar result;

    public SOPretraziVeterinara(DBConnectionFactory dbFactory) {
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
        result = (Veterinar) db.rowSelectObject(object);
        if (result == null) {
            throw new IllegalArgumentException("Veterinar nije pronađen.");
        }
    }

    public Veterinar getResult() {
        return result;
    }
}
