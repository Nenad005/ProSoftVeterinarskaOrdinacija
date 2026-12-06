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
import rs.fon.veterinarska.client.session.Session;
import rs.fon.veterinarska.common.communication.ClientRequest;
import rs.fon.veterinarska.common.communication.LoginRequest;
import rs.fon.veterinarska.common.communication.ResponseStatus;
import rs.fon.veterinarska.common.communication.ServerResponse;
import rs.fon.veterinarska.common.constants.Operations;
import rs.fon.veterinarska.common.domain.Veterinar;

/**
 *
 * @author nenad
 */
public class UIController {
    private static final Logger LOGGER = Logger.getLogger(UIController.class.getName());
    private boolean loginInProgress;
    private Session sesija;
    private CommunicationController communication;
    private LoginForm loginForm;
    private ClientForm clientForm;
    private static UIController INSTANCE;
    
    private UIController() {}
    
    public static synchronized UIController getInstance() {
        if (INSTANCE == null) {
            UIController controller = new UIController();
            controller.sesija = new Session();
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
        if (loginInProgress || sesija.isAuthentificated()) {
            return;
        }
        loginInProgress = true;
        try {
            communication.connect("localhost", 3000);
            ServerResponse response = communication.sendRequest(new ClientRequest(
                Operations.LOGIN,
                new LoginRequest(email == null ? null : email.trim(), lozinka)
            ));
            if (response == null 
             || response.getStatus() == null 
             || (response.getStatus() == ResponseStatus.SUCCESS && !(response.getResponse() instanceof Veterinar))) 
            {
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
    
    public Session getSesstion() {
        return sesija;
    }
}   
