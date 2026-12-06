/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.client.session;
import rs.fon.veterinarska.common.domain.Veterinar;

/**
 *
 * @author nenad
 */
public class Session {
    //temporary implementation
    private Veterinar veterinar;

    public Session(Veterinar veterinar) {
        this.veterinar = veterinar;
    }
    
    public Session() {
        
    }

    public Veterinar getVeterinar() {
        return veterinar;
    }

    public void setVeterinar(Veterinar veterinar) {
        this.veterinar = veterinar;
    } 
    
    public boolean isAuthentificated() {
        return veterinar != null;
    }
}
