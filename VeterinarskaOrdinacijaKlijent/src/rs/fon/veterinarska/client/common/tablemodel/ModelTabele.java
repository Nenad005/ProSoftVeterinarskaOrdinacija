package rs.fon.veterinarska.client.common.tablemodel;

import java.util.List;
import java.util.function.Function;
import javax.swing.table.AbstractTableModel;

public abstract class ModelTabele<T> extends AbstractTableModel {
    protected record Kolona<T>(String naziv, Class<?> tip, Function<T, ?> vrednost) {
    }

    private final List<Kolona<T>> kolone;
    private List<T> redovi = List.of();

    protected ModelTabele(List<Kolona<T>> kolone) {
        this.kolone = List.copyOf(kolone);
    }

    public final void setRedovi(List<? extends T> redovi) {
        this.redovi = List.copyOf(redovi);
        fireTableDataChanged();
    }

    public final T getRed(int indeks) {
        return redovi.get(indeks);
    }

    @Override
    public final int getRowCount() {
        return redovi.size();
    }

    @Override
    public final int getColumnCount() {
        return kolone.size();
    }

    @Override
    public final String getColumnName(int kolona) {
        return kolone.get(kolona).naziv();
    }

    @Override
    public final Class<?> getColumnClass(int kolona) {
        return kolone.get(kolona).tip();
    }

    @Override
    public final Object getValueAt(int red, int kolona) {
        return kolone.get(kolona).vrednost().apply(getRed(red));
    }

    @Override
    public final boolean isCellEditable(int red, int kolona) {
        return false;
    }
}
