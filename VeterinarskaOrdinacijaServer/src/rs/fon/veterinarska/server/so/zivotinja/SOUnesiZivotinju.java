package rs.fon.veterinarska.server.so.zivotinja;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.Zivotinja;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiZivotinju extends AbstractUnesi<Zivotinja> {
    public SOUnesiZivotinju(DBConnectionFactory dbFactory) {
        super(dbFactory, Zivotinja.class);
    }

    @Override
    protected Zivotinja unesi(Zivotinja zivotinja) throws SQLException {
        if (zivotinja.getVrsta() == null || zivotinja.getVrsta().getIdVrsta() == null) {
            throw new IllegalArgumentException("Izaberite vrstu životinje.");
        }
        if (zivotinja.getPol() == null) {
            throw new IllegalArgumentException("Izaberite pol životinje.");
        }
        int id = db.rowInsertAndGetId(zivotinja);
        return new Zivotinja(id, null, null, null, null, null, null);
    }
}
