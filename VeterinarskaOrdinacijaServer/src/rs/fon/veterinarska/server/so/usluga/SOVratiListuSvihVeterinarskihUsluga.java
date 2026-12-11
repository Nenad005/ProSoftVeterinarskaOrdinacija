package rs.fon.veterinarska.server.so.usluga;

import java.sql.SQLException;
import java.util.ArrayList;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuSvihVeterinarskihUsluga extends AbstractSO {

    private ArrayList<VeterinarskaUsluga> result;

    public SOVratiListuSvihVeterinarskihUsluga(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        result = new ArrayList<>();
        for (IAbstractDomainObject usluga : db.rowSelect(new VeterinarskaUsluga())) {
            result.add((VeterinarskaUsluga) usluga);
        }
    }

    public ArrayList<VeterinarskaUsluga> getResult() {
        return result;
    }
}
