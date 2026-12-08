/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.client.forms.components;

import java.awt.BorderLayout;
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
                panel.addApplyActionsListener(e -> apply.run());
                panel.addCancelActionsListener(e -> cancel.run());
                yield panel;
            }
            case ZAPIS -> {
                var panel = new DetaljiEditActions();
                panel.addChangeActionsListener(e -> change.run());
                panel.addDeleteActionsListener(e -> delete.run());
                panel.addCancelActionsListener(e -> cancel.run());
                yield panel;
            }
            case KREIRANJE -> {
                var panel = new DetaljiAddActions();
                panel.addSaveActionsListener(e -> save.run());
                panel.addCancelActionsListener(e -> cancel.run());
                yield panel;
            }
        };

        pnlActions.add(actions, BorderLayout.CENTER);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
//        pack();
    }

    protected abstract void cancel();

    protected abstract void save();

    protected abstract void change();

    protected abstract void delete();

    protected abstract void apply();
}
