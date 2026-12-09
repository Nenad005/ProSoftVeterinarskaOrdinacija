package rs.fon.veterinarska.server.so.vrstazivotinje;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.VrstaZivotinje;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;

public class SOUnesiVrstuZivotinje extends AbstractUnesi<VrstaZivotinje> {
    public SOUnesiVrstuZivotinje(DBConnectionFactory dbFactory) {
        super(dbFactory, VrstaZivotinje.class);
    }

    @Override
    protected VrstaZivotinje unesi(VrstaZivotinje vrsta) throws SQLException {
        String naziv = vrsta.getNaziv();
        if (naziv == null || naziv.isBlank()) {
            throw new IllegalArgumentException("Naziv vrste životinje je obavezan.");
        }
        int id = db.rowInsertAndGetId(new VrstaZivotinje(null, naziv.trim(), vrsta.getNapomene()));
        return new VrstaZivotinje(id, null, null);
    }
}
