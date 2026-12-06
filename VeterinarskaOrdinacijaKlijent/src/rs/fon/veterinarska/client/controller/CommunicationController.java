/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.client.controller;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.Objects;
import rs.fon.veterinarska.common.communication.ClientRequest;
import rs.fon.veterinarska.common.communication.ServerResponse;

/**
 *
 * @author nenad
 */
public class CommunicationController {
    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 15000;

    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    public synchronized void connect(String host, int port) throws IOException {
        if (socket != null && !socket.isClosed()) {
            return;
        }

        Socket connection = new Socket();
        try {
            connection.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            connection.setSoTimeout(READ_TIMEOUT_MS);
            ObjectOutputStream newOutput = new ObjectOutputStream(connection.getOutputStream());
            newOutput.flush();
            ObjectInputStream newInput = new ObjectInputStream(connection.getInputStream());

            socket = connection;
            output = newOutput;
            input = newInput;
        } catch (IOException | RuntimeException ex) {
            try {
                connection.close();
            } catch (IOException closeEx) {
                ex.addSuppressed(closeEx);
            }
            throw ex;
        }
    }

    public synchronized ServerResponse sendRequest(ClientRequest request) throws IOException, ClassNotFoundException 
    {
        Objects.requireNonNull(request, "Zahtev ne sme biti null.");
        if (socket == null || socket.isClosed() || output == null || input == null) {
            throw new IOException("Klijent nije povezan sa serverom.");
        }
        try {
            output.reset();
            output.writeObject(request);
            output.flush();

            Object response = input.readObject();
            if (!(response instanceof ServerResponse)) {
                throw new IOException("Server je vratio neispravan tip odgovora.");
            }
            return (ServerResponse) response;
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            try {
                disconnect();
            } catch (IOException closeEx) {
                ex.addSuppressed(closeEx);
            }
            throw ex;
        }
    }

    public synchronized void disconnect() throws IOException {
        try {
            if (socket != null) {
                socket.close();
            }
        } finally {
            socket = null;
            output = null;
            input = null;
        }
    }
}
