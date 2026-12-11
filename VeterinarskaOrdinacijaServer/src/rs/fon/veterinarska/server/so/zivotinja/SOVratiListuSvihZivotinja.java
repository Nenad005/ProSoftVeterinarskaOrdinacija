package rs.fon.veterinarska.server.so.zivotinja;

import java.sql.SQLException;
import java.util.ArrayList;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.Zivotinja;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuSvihZivotinja extends AbstractSO {

    private ArrayList<Zivotinja> result;

    public SOVratiListuSvihZivotinja(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        result = new ArrayList<>();
        for (IAbstractDomainObject zivotinja : db.rowSelect(new Zivotinja())) {
            result.add((Zivotinja) zivotinja);
        }
    }

    public ArrayList<Zivotinja> getResult() {
        return result;
    }
}
