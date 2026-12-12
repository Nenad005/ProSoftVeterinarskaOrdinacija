/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.client.common.components;

import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import rs.fon.veterinarska.common.domain.VeterinarskaUsluga;

/**
 *
 * @author nenad
 */
public abstract class DetaljiForm extends JFrame {

    protected DetaljiFormMode mode = DetaljiFormMode.PRETRAGA;
    private DetaljiSearchActions searchActions = null;
    private DetaljiEditActions editActions = null;
    private DetaljiAddActions addActions = null;

    public DetaljiForm(DetaljiFormMode mode) {
        this.mode = mode;
    }

    protected final void initDetalji(
            JPanel pnlActions,
            Runnable apply, Runnable save, Runnable change,
            Runnable delete, Runnable cancel) {

        pnlActions.setLayout(new BorderLayout());

        JPanel actions = switch (mode) {
            case PRETRAGA -> {
                var panel = new DetaljiSearchActions();
                panel.addApplyActionsListener(listener(apply));
                panel.addCancelActionsListener(listener(cancel));
                yield panel;
            }
            case ZAPIS -> {
                var panel = new DetaljiEditActions();
                panel.addChangeActionsListener(listener(change));
                panel.addDeleteActionsListener(listener(delete));
                panel.addCancelActionsListener(listener(cancel));
                yield panel;
            }
            case KREIRANJE -> {
                var panel = new DetaljiAddActions();
                panel.addSaveActionsListener(listener(save));
                panel.addCancelActionsListener(listener(cancel));
                yield panel;
            }
        };

        pnlActions.add(actions, BorderLayout.CENTER);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
//        pack();
    }

    private static ActionListener listener(Runnable akcija) {
        return akcija == null ? null : e -> akcija.run();
    }

    protected abstract void cancel();

    protected abstract void save();

    protected abstract void change();

    protected abstract void delete();

    protected abstract void apply();
}
