/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.client.controller;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import rs.fon.veterinarska.client.forms.ClientForm;
import rs.fon.veterinarska.client.forms.LoginForm;
import rs.fon.veterinarska.common.communication.ClientRequest;
import rs.fon.veterinarska.common.communication.LoginRequest;
import rs.fon.veterinarska.common.communication.ResponseStatus;
import rs.fon.veterinarska.common.communication.ServerResponse;
import rs.fon.veterinarska.common.constants.Operations;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.common.session.Sesija;

/**
 *
 * @author nenad
 */
public class UIController {
    private static final Logger LOGGER = Logger.getLogger(UIController.class.getName());
    private boolean loginInProgress;
    private final Sesija sesija = new Sesija();
    private CommunicationController communication;
    private LoginForm loginForm;
    private ClientForm clientForm;
    private static UIController INSTANCE;
    
    private UIController() {}
    
    public static synchronized UIController getInstance() {
        if (INSTANCE == null) {
            UIController controller = new UIController();
            controller.communication = new CommunicationController();
            
            INSTANCE = controller;
        }
        return INSTANCE;
    }
    
    public void start(){
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::start);
            return;
        }
        loginForm = new LoginForm();
        loginForm.setLocationRelativeTo(null);
        loginForm.setVisible(true);
    }
    
    public void login(String email, String lozinka) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> login(email, lozinka));
            return;
        }
        if (loginInProgress || sesija.isPrijavljen()) {
            return;
        }
        loginInProgress = true;
        try {
            communication.connect("localhost", 3000);
            ServerResponse response = communication.sendRequest(new ClientRequest(
                Operations.LOGIN,
                new LoginRequest(email == null ? null : email.trim(), lozinka)
            ));
            if (response.getStatus() == null
                    || (response.getStatus() == ResponseStatus.SUCCESS && !(response.getResponse() instanceof Veterinar))) {
                throw new IOException("Server je vratio neispravan odgovor na prijavu.");
            }

            if (response.getStatus() == ResponseStatus.SUCCESS) {
                clientForm = new ClientForm();
                sesija.setVeterinar((Veterinar) response.getResponse());
                clientForm.setLocationRelativeTo(null);
                clientForm.setVisible(true);
                if (loginForm != null) {
                    loginForm.dispose();
                }
            } else {
                sesija.setVeterinar(null);
                communication.disconnect();
                String message = response.getMessage();
                showLoginError(message == null || message.isBlank()
                    ? "Prijava nije uspela." : message);
            }
        } catch (IOException | ClassNotFoundException ex) {
            sesija.setVeterinar(null);
            try {
                communication.disconnect();
            } catch (IOException closeEx) {
                ex.addSuppressed(closeEx);
            }
            LOGGER.log(Level.WARNING, "Greška tokom prijave.", ex);
            showLoginError("Komunikacija sa serverom nije uspela. Proverite da li je server pokrenut.");
        } finally {
            loginInProgress = false;
        }
    }

    private void showLoginError(String message) {
        JOptionPane.showMessageDialog(
            loginForm, message, "Prijava nije uspela", JOptionPane.ERROR_MESSAGE
        );
    }

    public ServerResponse obradi(int operacija, Object parametar) {
        try {
            ServerResponse odgovor = switch (operacija) {
                case Operations.UNESI_IZVESTAJ_O_PREGLEDU, Operations.PRETRAZI_IZVESTAJ_O_PREGLEDU,
                     Operations.PROMENI_IZVESTAJ_O_PREGLEDU, Operations.OBRISI_IZVESTAJ_O_PREGLEDU,
                     Operations.VRATI_LISTU_IZVESTAJA_O_PREGLEDU,
                     Operations.UNESI_VETERINARA, Operations.PRETRAZI_VETERINARA,
                     Operations.PROMENI_VETERINARA, Operations.OBRISI_VETERINARA,
                     Operations.VRATI_LISTU_VETERINARA, Operations.VRATI_LISTU_SVIH_VETERINARA,
                     Operations.UNESI_ZIVOTINJU, Operations.PRETRAZI_ZIVOTINJU,
                     Operations.PROMENI_ZIVOTINJU, Operations.OBRISI_ZIVOTINJU,
                     Operations.VRATI_LISTU_ZIVOTINJA, Operations.VRATI_LISTU_SVIH_ZIVOTINJA,
                     Operations.UNESI_VETERINARSKU_USLUGU, Operations.PRETRAZI_VETERINARSKU_USLUGU,
                     Operations.PROMENI_VETERINARSKU_USLUGU, Operations.OBRISI_VETERINARSKU_USLUGU,
                     Operations.VRATI_LISTU_VETERINARSKIH_USLUGA, Operations.VRATI_LISTU_SVIH_VETERINARSKIH_USLUGA,
                     Operations.UNESI_VRSTU_ZIVOTINJE, Operations.PRETRAZI_VRSTU_ZIVOTINJE,
                     Operations.PROMENI_VRSTU_ZIVOTINJE, Operations.OBRISI_VRSTU_ZIVOTINJE,
                     Operations.VRATI_LISTU_VRSTA_ZIVOTINJA, Operations.VRATI_LISTU_SVIH_VRSTA_ZIVOTINJA,
                     Operations.UNESI_STRUCNU_KVALIFIKACIJU, Operations.PRETRAZI_STRUCNU_KVALIFIKACIJU,
                     Operations.PROMENI_STRUCNU_KVALIFIKACIJU, Operations.OBRISI_STRUCNU_KVALIFIKACIJU,
                     Operations.VRATI_LISTU_STRUCNIH_KVALIFIKACIJA, Operations.VRATI_LISTU_SVIH_STRUCNIH_KVALIFIKACIJA ->
                        communication.sendRequest(new ClientRequest(operacija, parametar));
                default -> new ServerResponse(null, "Nepoznata operacija.", ResponseStatus.ERROR);
            };
            if (odgovor.getStatus() == null) {
                return new ServerResponse(null, "Server nije vratio status operacije.", ResponseStatus.ERROR);
            }
            return odgovor;
        } catch (IOException | ClassNotFoundException ex) {
            LOGGER.log(Level.WARNING, "Greška u komunikaciji sa serverom.", ex);
            return new ServerResponse(null, "Komunikacija sa serverom nije uspela.", ResponseStatus.ERROR);
        }
    }
    
    public Sesija getSesija() {
        return sesija;
    }
}   
