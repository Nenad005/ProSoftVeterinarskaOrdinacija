package rs.fon.veterinarska.client.common.components;

import java.awt.Component;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import rs.fon.veterinarska.client.common.tablemodel.ModelTabele;
import rs.fon.veterinarska.client.controller.UIController;
import rs.fon.veterinarska.common.communication.ResponseStatus;

public final class UcitavanjeListe {
    private UcitavanjeListe() {
    }

    public static <T> void ucitajPriPrikazu(Component panel, ModelTabele<T> model, Class<T> tipReda, int operacija) {
        panel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && panel.isShowing()) {
                SwingUtilities.invokeLater(() -> {
                    if (panel.isShowing() && UIController.getInstance().getSesija().isPrijavljen()) {
                        ucitaj(panel, model, tipReda, operacija);
                    }
                });
            }
        });
    }

    public static <T> void ucitaj(Component roditelj, ModelTabele<T> model, Class<T> tipReda, int operacija) {
        var odgovor = UIController.getInstance().obradi(operacija, null);
        if (odgovor.getStatus() != ResponseStatus.SUCCESS) {
            JOptionPane.showMessageDialog(roditelj, odgovor.getMessage());
            return;
        }
        if (!(odgovor.getResponse() instanceof List<?> lista)) {
            JOptionPane.showMessageDialog(roditelj, "Server nije vratio listu zapisa.");
            return;
        }
        List<T> redovi = new ArrayList<>();
        for (Object zapis : lista) {
            if (!tipReda.isInstance(zapis)) {
                JOptionPane.showMessageDialog(roditelj, "Server je vratio neispravan zapis.");
                return;
            }
            redovi.add(tipReda.cast(zapis));
        }
        model.setRedovi(redovi);
    }
}
