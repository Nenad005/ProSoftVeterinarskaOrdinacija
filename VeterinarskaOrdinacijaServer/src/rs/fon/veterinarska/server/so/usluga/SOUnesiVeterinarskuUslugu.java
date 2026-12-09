package rs.fon.veterinarska.server.so.usluga;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiVeterinarskuUslugu extends AbstractUnesi<VeterinarskaUsluga> {
    public SOUnesiVeterinarskuUslugu(DBConnectionFactory dbFactory) {
        super(dbFactory, VeterinarskaUsluga.class);
    }

    @Override
    protected VeterinarskaUsluga unesi(VeterinarskaUsluga usluga) throws SQLException {
        int id = db.rowInsertAndGetId(usluga);
        return new VeterinarskaUsluga(id, null, null, null);
    }
}
