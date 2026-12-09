package rs.fon.veterinarska.client.forms.zivotinja;

import java.util.List;
import java.util.Objects;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import rs.fon.veterinarska.client.forms.components.DetaljiForm;
import rs.fon.veterinarska.client.forms.components.DetaljiFormMode;
import rs.fon.veterinarska.common.domain.Pol;
import rs.fon.veterinarska.common.domain.VrstaZivotinje;
import rs.fon.veterinarska.common.domain.Zivotinja;

public class ZivotinjaDetaljiForm extends DetaljiForm {
    private final Zivotinja zivotinja;

    public ZivotinjaDetaljiForm() {
        this(DetaljiFormMode.KREIRANJE, new Zivotinja());
    }

    public ZivotinjaDetaljiForm(DetaljiFormMode mode, Zivotinja zivotinja) {
        super(mode);
        this.zivotinja = zivotinja;
        initComponents();
        setTitle(switch (mode) {
            case PRETRAGA -> "Životinja: kriterijum pretrage";
            case KREIRANJE -> "Nova životinja";
            case ZAPIS -> "Životinja: " + zivotinja.getIme();
        });

        tfId.setText(Objects.toString(zivotinja.getIdZivotinja(), ""));
        tfId.setEditable(mode == DetaljiFormMode.PRETRAGA);
        tfIme.setText(zivotinja.getIme());
        tfGodina.setText(Objects.toString(zivotinja.getGodRodjenja(), ""));
        cbPol.setModel(new DefaultComboBoxModel<>(Pol.values()));
        cbPol.setSelectedItem(zivotinja.getPol());
        tfMikrocip.setText(zivotinja.getBrojMikrocipa());
        tfRasa.setText(zivotinja.getRasa());
        setVrste(List.of());

        if (mode == DetaljiFormMode.PRETRAGA) {
            tfGodina.setEnabled(false);
            cbPol.setSelectedItem(null);
            cbPol.setEnabled(false);
            tfMikrocip.setEnabled(false);
            tfRasa.setEnabled(false);
        }

        initDetalji(pnlActions, this::apply, this::save, this::change, this::delete, this::cancel);
        pack();
    }

    void setVrste(List<VrstaZivotinje> vrste) {
        VrstaZivotinje trenutnaVrsta = zivotinja.getVrsta();
        DefaultComboBoxModel<VrstaZivotinje> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (VrstaZivotinje vrsta : vrste) {
            model.addElement(vrsta);
            if (trenutnaVrsta != null && Objects.equals(vrsta.getIdVrsta(), trenutnaVrsta.getIdVrsta())) {
                model.setSelectedItem(vrsta);
            }
        }
        if (trenutnaVrsta != null && model.getSelectedItem() == null) {
            model.addElement(trenutnaVrsta);
            model.setSelectedItem(trenutnaVrsta);
        }
        cbVrsta.setModel(model);
    }

    @Override
    protected void apply() {
        Integer id;
        try {
            id = procitajId(tfId.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "ID životinje mora biti pozitivan ceo broj.");
            return;
        }
        VrstaZivotinje vrsta = (VrstaZivotinje) cbVrsta.getSelectedItem();
        String ime = tfIme.getText().trim();
        if (id != null && (!ime.isEmpty() || vrsta != null)) {
            JOptionPane.showMessageDialog(this, "Pretraži samo po ID-u ili po imenu i vrsti.");
            return;
        }
        zivotinja.setIdZivotinja(id);
        zivotinja.setIme(ime.isEmpty() ? null : ime);
        zivotinja.setVrsta(vrsta);
    }

    private static Integer procitajId(String tekst) {
        if (tekst.isBlank()) {
            return null;
        }
        int id = Integer.parseInt(tekst.trim());
        if (id <= 0) {
            throw new IllegalArgumentException();
        }
        return id;
    }

    @Override
    protected void cancel() {
        dispose();
    }

    @Override
    protected void save() {
        JOptionPane.showMessageDialog(this, "Kreiranje životinje još nije povezano sa serverom.");
    }

    @Override
    protected void change() {
        JOptionPane.showMessageDialog(this, "Izmena životinje još nije povezana sa serverom.");
    }

    @Override
    protected void delete() {
        JOptionPane.showMessageDialog(this, "Brisanje životinje još nije povezano sa serverom.");
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblId = new javax.swing.JLabel();
        tfId = new javax.swing.JTextField();
        lblIme = new javax.swing.JLabel();
        tfIme = new javax.swing.JTextField();
        lblGodina = new javax.swing.JLabel();
        tfGodina = new javax.swing.JTextField();
        lblPol = new javax.swing.JLabel();
        cbPol = new javax.swing.JComboBox<>();
        lblMikrocip = new javax.swing.JLabel();
        tfMikrocip = new javax.swing.JTextField();
        lblRasa = new javax.swing.JLabel();
        tfRasa = new javax.swing.JTextField();
        lblVrsta = new javax.swing.JLabel();
        pnlActions = new javax.swing.JPanel();
        cbVrsta = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblId.setText("id :");
        getContentPane().add(lblId, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 19, -1, -1));
        getContentPane().add(tfId, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 14, 100, -1));

        lblIme.setText("Ime :");
        getContentPane().add(lblIme, new org.netbeans.lib.awtextra.AbsoluteConstraints(54, 58, -1, -1));
        getContentPane().add(tfIme, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 53, 100, -1));

        lblGodina.setText("Godina rođenja:");
        getContentPane().add(lblGodina, new org.netbeans.lib.awtextra.AbsoluteConstraints(17, 97, -1, -1));
        getContentPane().add(tfGodina, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 92, 100, -1));

        lblPol.setText("Pol:");
        getContentPane().add(lblPol, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 136, -1, -1));
        getContentPane().add(cbPol, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 131, 100, -1));

        lblMikrocip.setText("Broj mikročipa:");
        getContentPane().add(lblMikrocip, new org.netbeans.lib.awtextra.AbsoluteConstraints(17, 175, -1, -1));
        getContentPane().add(tfMikrocip, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 170, 100, -1));

        lblRasa.setText("Rasa:");
        getContentPane().add(lblRasa, new org.netbeans.lib.awtextra.AbsoluteConstraints(65, 214, -1, -1));
        getContentPane().add(tfRasa, new org.netbeans.lib.awtextra.AbsoluteConstraints(112, 209, 100, -1));

        lblVrsta.setText("Vrsta:");
        getContentPane().add(lblVrsta, new org.netbeans.lib.awtextra.AbsoluteConstraints(54, 253, -1, -1));

        javax.swing.GroupLayout pnlActionsLayout = new javax.swing.GroupLayout(pnlActions);
        pnlActions.setLayout(pnlActionsLayout);
        pnlActionsLayout.setHorizontalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 347, Short.MAX_VALUE)
        );
        pnlActionsLayout.setVerticalGroup(
            pnlActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 35, Short.MAX_VALUE)
        );

        getContentPane().add(pnlActions, new org.netbeans.lib.awtextra.AbsoluteConstraints(17, 290, 347, -1));

        getContentPane().add(cbVrsta, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 250, 100, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<rs.fon.veterinarska.common.domain.Pol> cbPol;
    private javax.swing.JComboBox<rs.fon.veterinarska.common.domain.VrstaZivotinje> cbVrsta;
    private javax.swing.JLabel lblGodina;
    private javax.swing.JLabel lblId;
    private javax.swing.JLabel lblIme;
    private javax.swing.JLabel lblMikrocip;
    private javax.swing.JLabel lblPol;
    private javax.swing.JLabel lblRasa;
    private javax.swing.JLabel lblVrsta;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JTextField tfGodina;
    private javax.swing.JTextField tfId;
    private javax.swing.JTextField tfIme;
    private javax.swing.JTextField tfMikrocip;
    private javax.swing.JTextField tfRasa;
    // End of variables declaration//GEN-END:variables
}
