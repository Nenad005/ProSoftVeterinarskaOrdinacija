package rs.fon.veterinarska.server.so.izvestaj;

import java.sql.SQLException;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.IzvestajOPregledu;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOPretraziIzvestajOPregledu extends AbstractSO {

    private IzvestajOPregledu result;

    public SOPretraziIzvestajOPregledu(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
        if (!(object instanceof IzvestajOPregledu izvestaj) || object.getClass() != IzvestajOPregledu.class
                || izvestaj.getIdIzvestaj() == null || izvestaj.getIdIzvestaj() <= 0) {
            throw new IllegalArgumentException("Izaberite izveštaj o pregledu.");
        }
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        result = (IzvestajOPregledu) db.rowSelectObject(object);
        if (result == null) {
            throw new IllegalArgumentException("Izveštaj o pregledu nije pronađen.");
        }
    }

    public IzvestajOPregledu getResult() {
        return result;
    }
}
