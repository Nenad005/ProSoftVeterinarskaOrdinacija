package rs.fon.veterinarska.server.so.kvalifikacija;

import java.sql.SQLException;
import java.util.ArrayList;
import rs.fon.veterinarska.server.so.AbstractSO;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.StrucnaKvalifikacija;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

/**
 *
 * @author nenad
 */
public class SOVratiListuSvihStrucnihKvalifikacija extends AbstractSO {

    private ArrayList<StrucnaKvalifikacija> result;

    public SOVratiListuSvihStrucnihKvalifikacija(DBConnectionFactory dbFactory) {
        super(dbFactory);
    }

    @Override
    protected void validate(IAbstractDomainObject object) {
        result = null;
    }

    @Override
    protected void executeOperation(IAbstractDomainObject object) throws SQLException {
        result = new ArrayList<>();
        for (IAbstractDomainObject kvalifikacija : db.rowSelect(new StrucnaKvalifikacija())) {
            result.add((StrucnaKvalifikacija) kvalifikacija);
        }
    }

    public ArrayList<StrucnaKvalifikacija> getResult() {
        return result;
    }
}
