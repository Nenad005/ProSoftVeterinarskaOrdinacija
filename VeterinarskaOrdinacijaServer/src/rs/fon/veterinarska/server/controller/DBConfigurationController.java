/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.server.controller;

import java.io.IOException;
import java.awt.Component;
import javax.swing.JOptionPane;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.configuration.DBConfiguration;

/**
 *
 * @author nenad
 */
public class DBConfigurationController {

    private final Component parent;

    public DBConfigurationController(Component parent) {
        this.parent = parent;
    }

    public void testConnection(String host, String port, String database, String username, String password) {
        System.out.println("Kontroler testira");
        boolean success = DBConnectionFactory.testConnection(host, port, database, username, password);

        JOptionPane.showMessageDialog(
                parent,
                success ? "Konekcija sa bazom je uspešna." : "Konekcija sa bazom nije uspela. Proverite parametre konekcije.",
                "Test konekcije",
                success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );
    }

    public boolean saveConfiguration(String host, String port, String database, String username, String password) {
        System.out.println("Kontroler cuva");
        try {
            DBConfiguration config = DBConfiguration.getInstance();

            String oldHost = config.getHost();
            String oldPort = config.getPort();
            String oldDatabase = config.getName();
            String oldUsername = config.getUser();
            String oldPassword = config.getPassword();

            config.setConfiguration(host, port, database, username, password);

            try {
                config.save();
            } catch (IOException ex) {
                config.setConfiguration(
                        oldHost, oldPort, oldDatabase, oldUsername, oldPassword
                );
                throw ex; 
            }

            JOptionPane.showMessageDialog(parent, "Konfiguracija je sačuvana.");
            return true;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Čuvanje konfiguracije nije uspelo: " + ex.getMessage(),
                    "Greška",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }
}
