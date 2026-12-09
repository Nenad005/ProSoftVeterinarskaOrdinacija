/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.common.session;

import rs.fon.veterinarska.common.domain.Veterinar;

/**
 *
 * @author nenad
 */
public class Sesija {
    private Veterinar veterinar;

    public Veterinar getVeterinar() {
        return veterinar;
    }

    public void setVeterinar(Veterinar veterinar) {
        this.veterinar = veterinar;
    } 
    
    public boolean isPrijavljen() {
        return veterinar != null;
    }
}
