package rs.fon.veterinarska.server.so.veterinar;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuSvihVeterinara extends SOVratiListuVeterinara {

    public SOVratiListuSvihVeterinara(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        super.validate(null);
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        super.executeOperation(null);
    }
}
