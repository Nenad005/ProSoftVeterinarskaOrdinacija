/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.server.controller;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.security.auth.login.FailedLoginException;
import rs.fon.veterinarska.common.communication.ClientRequest;
import rs.fon.veterinarska.common.communication.LoginRequest;
import rs.fon.veterinarska.common.communication.ResponseStatus;
import rs.fon.veterinarska.common.communication.ServerResponse;
import rs.fon.veterinarska.common.constants.Operations;
import rs.fon.veterinarska.common.domain.VrstaZivotinje;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.izvestaj.SOVratiListuIzvestajaOPregledu;
import rs.fon.veterinarska.server.so.vrstazivotinje.SOVratiListuSvihVrstaZivotinja;
import rs.fon.veterinarska.server.so.veterinar.SOPrijaviVeterinara;

/**
 *
 * @author nenad
 */
public class ServerController {
    private static final Logger LOGGER = Logger.getLogger(ServerController.class.getName());

    public static ServerResponse odgovoriKlijentu(ClientRequest req) throws Exception {
        ServerResponse res = new ServerResponse();
        
        switch(req.getOperation()) {
            case Operations.LOGIN: {
                if (!(req.getParameter() instanceof LoginRequest)) {
                    return new ServerResponse(null, "Neispravan zahtev za prijavu.", ResponseStatus.ERROR);
                }
                LoginRequest login = (LoginRequest) req.getParameter();
                try {
                    SOPrijaviVeterinara prijava = new SOPrijaviVeterinara(
                        new DBConnectionFactory(), login.getEmail(), login.getPassword()
                    );
                    prijava.execute(null);
                    return new ServerResponse(
                        prijava.getResult(), "Prijava je uspešna.", ResponseStatus.SUCCESS
                    );
                } catch (FailedLoginException ex) {
                    return new ServerResponse(null, ex.getMessage(), ResponseStatus.ERROR);
                } catch (Exception ex) {
                    LOGGER.log(Level.SEVERE, "Greška prilikom prijave veterinara.", ex);
                    return new ServerResponse(
                        null, "Prijava trenutno nije moguća. Pokušajte ponovo.", ResponseStatus.ERROR
                    );
                }
            }
            case Operations.VRATI_LISTU_SVIH_VRSTA_ZIVOTINJA:
                System.out.println("dosao do slucaja");
                SOVratiListuSvihVrstaZivotinja so = new SOVratiListuSvihVrstaZivotinja(new DBConnectionFactory());
                System.out.println("Parametar je " + req.getParameter());
                so.execute(null);
                
                System.out.println("napravio so");
                List<VrstaZivotinje> rezultat = so.getResult();
                System.out.println("dobio rezultat");
                res.setResponse(rezultat);
                res.setStatus(ResponseStatus.SUCCESS);
                res.setMessage("Uspeno");
                break;
            default:
                break;
        }
        System.out.println("odgovorio klijentu");
        return res;
    }
}
