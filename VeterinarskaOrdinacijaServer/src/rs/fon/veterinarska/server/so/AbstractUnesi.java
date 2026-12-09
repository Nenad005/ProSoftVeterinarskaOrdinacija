package rs.fon.veterinarska.server.so;

import java.sql.SQLException;
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.server.db.DBConnectionFactory;

public abstract class AbstractUnesi<T extends IAbstractDomainObject> extends AbstractSO {
    private final Class<T> tip;
    private T result;

    protected AbstractUnesi(DBConnectionFactory dbFactory, Class<T> tip) {
        super(dbFactory);
        this.tip = tip;
    }

    @Override
    protected final void validate(IAbstractDomainObject object) {
        result = null;
        if (object == null || object.getClass() != tip) {
            throw new IllegalArgumentException("Očekivani podaci za unos: " + tip.getSimpleName() + ".");
        }
        if (!object.getIdentificationCriteria().isBlank()) {
            throw new IllegalArgumentException("ID novog zapisa dodeljuje baza.");
        }
    }

    @Override
    protected final void executeOperation(IAbstractDomainObject object) throws SQLException {
        T kljuc = unesi(tip.cast(object));
        result = tip.cast(db.rowSelectObject(kljuc));
        if (result == null) {
            throw new SQLException("Sistem ne može da učita uneti zapis.");
        }
    }

    protected abstract T unesi(T object) throws SQLException;

    public final T getResult() {
        return result;
    }
}
