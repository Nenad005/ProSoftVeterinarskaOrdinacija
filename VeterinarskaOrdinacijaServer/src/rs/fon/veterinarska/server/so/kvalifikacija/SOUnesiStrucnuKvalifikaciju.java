package rs.fon.veterinarska.server.so.kvalifikacija;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.StrucnaKvalifikacija;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiStrucnuKvalifikaciju extends AbstractUnesi<StrucnaKvalifikacija> {
    public SOUnesiStrucnuKvalifikaciju(DBConnectionFactory dbFactory) {
        super(dbFactory, StrucnaKvalifikacija.class);
    }

    @Override
    protected StrucnaKvalifikacija unesi(StrucnaKvalifikacija kvalifikacija) throws SQLException {
        int id = db.rowInsertAndGetId(kvalifikacija);
        return new StrucnaKvalifikacija(id, null, null);
    }
}
