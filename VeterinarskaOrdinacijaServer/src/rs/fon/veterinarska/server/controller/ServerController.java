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
import rs.fon.veterinarska.common.domain.IAbstractDomainObject;
import rs.fon.veterinarska.common.domain.Veterinar;
import rs.fon.veterinarska.common.domain.VrstaZivotinje;
import rs.fon.veterinarska.common.session.Sesija;
import rs.fon.veterinarska.server.db.DBConnectionFactory;
import rs.fon.veterinarska.server.so.AbstractUnesi;
import rs.fon.veterinarska.server.so.izvestaj.SOObrisiIzvestajOPregledu;
import rs.fon.veterinarska.server.so.izvestaj.SOPretraziIzvestajOPregledu;
import rs.fon.veterinarska.server.so.izvestaj.SOPromeniIzvestajOPregledu;
import rs.fon.veterinarska.server.so.izvestaj.SOUnesiIzvestajOPregledu;
import rs.fon.veterinarska.server.so.izvestaj.SOVratiListuIzvestajaOPregledu;
import rs.fon.veterinarska.server.so.kvalifikacija.SOUnesiStrucnuKvalifikaciju;
import rs.fon.veterinarska.server.so.kvalifikacija.SOVratiListuSvihStrucnihKvalifikacija;
import rs.fon.veterinarska.server.so.usluga.SOUnesiVeterinarskuUslugu;
import rs.fon.veterinarska.server.so.usluga.SOVratiListuSvihVeterinarskihUsluga;
import rs.fon.veterinarska.server.so.vrstazivotinje.SOVratiListuSvihVrstaZivotinja;
import rs.fon.veterinarska.server.so.vrstazivotinje.SOUnesiVrstuZivotinje;
import rs.fon.veterinarska.server.so.veterinar.SOObrisiVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOPretraziVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOPrijaviVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOPromeniVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOUnesiVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOVratiListuSvihVeterinara;
import rs.fon.veterinarska.server.so.veterinar.SOVratiListuVeterinara;
import rs.fon.veterinarska.server.so.zivotinja.SOUnesiZivotinju;
import rs.fon.veterinarska.server.so.zivotinja.SOVratiListuSvihZivotinja;

/**
 *
 * @author nenad
 */
public class ServerController {
    private static final Logger LOGGER = Logger.getLogger(ServerController.class.getName());

    public static ServerResponse odgovoriKlijentu(ClientRequest req) throws Exception {
        return odgovoriKlijentu(req, new Sesija());
    }

    public static ServerResponse odgovoriKlijentu(ClientRequest req, Sesija sesija) throws Exception {
        ServerResponse res = new ServerResponse();
        
        switch(req.getOperation()) {
            case Operations.LOGIN: {
                sesija.setVeterinar(null);
                if (!(req.getParameter() instanceof LoginRequest)) {
                    return new ServerResponse(null, "Neispravan zahtev za prijavu.", ResponseStatus.ERROR);
                }
                LoginRequest login = (LoginRequest) req.getParameter();
                try {
                    SOPrijaviVeterinara prijava = new SOPrijaviVeterinara(
                        new DBConnectionFactory(), login.getEmail(), login.getPassword()
                    );
                    prijava.execute(null);
                    Veterinar veterinar = prijava.getResult();
                    sesija.setVeterinar(veterinar);
                    return new ServerResponse(
                        veterinar, "Prijava je uspešna.", ResponseStatus.SUCCESS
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
            case Operations.UNESI_IZVESTAJ_O_PREGLEDU, Operations.UNESI_VETERINARA,
                    Operations.UNESI_ZIVOTINJU, Operations.UNESI_VETERINARSKU_USLUGU,
                    Operations.UNESI_VRSTU_ZIVOTINJE, Operations.UNESI_STRUCNU_KVALIFIKACIJU:
                if (!sesija.isPrijavljen()) {
                    return new ServerResponse(null, "Prijavite se pre unosa podataka.", ResponseStatus.ERROR);
                }
                return obradiUnos(req);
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
                return obradiEvidenciju(req, sesija);
        }
        System.out.println("odgovorio klijentu");
        return res;
    }

    private static ServerResponse obradiEvidenciju(ClientRequest req, Sesija sesija) {
        if (!sesija.isPrijavljen()) {
            return new ServerResponse(null, "Prijavite se pre rada sa podacima.", ResponseStatus.ERROR);
        }
        try {
            Object parametar = req.getParameter();
            if (parametar != null && !(parametar instanceof IAbstractDomainObject)) {
                throw new IllegalArgumentException("Neispravan parametar operacije.");
            }
            IAbstractDomainObject podaci = (IAbstractDomainObject) parametar;
            DBConnectionFactory factory = new DBConnectionFactory();
            return switch (req.getOperation()) {
                case Operations.VRATI_LISTU_IZVESTAJA_O_PREGLEDU -> {
                    var so = new SOVratiListuIzvestajaOPregledu(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Lista izveštaja je učitana.", ResponseStatus.SUCCESS);
                }
                case Operations.PRETRAZI_IZVESTAJ_O_PREGLEDU -> {
                    var so = new SOPretraziIzvestajOPregledu(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Izveštaj je pronađen.", ResponseStatus.SUCCESS);
                }
                case Operations.PROMENI_IZVESTAJ_O_PREGLEDU -> {
                    var so = new SOPromeniIzvestajOPregledu(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Izveštaj je promenjen.", ResponseStatus.SUCCESS);
                }
                case Operations.OBRISI_IZVESTAJ_O_PREGLEDU -> {
                    new SOObrisiIzvestajOPregledu(factory).execute(podaci);
                    yield new ServerResponse(null, "Izveštaj je obrisan.", ResponseStatus.SUCCESS);
                }
                case Operations.VRATI_LISTU_VETERINARA -> {
                    var so = new SOVratiListuVeterinara(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Lista veterinara je učitana.", ResponseStatus.SUCCESS);
                }
                case Operations.PRETRAZI_VETERINARA -> {
                    var so = new SOPretraziVeterinara(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Veterinar je pronađen.", ResponseStatus.SUCCESS);
                }
                case Operations.PROMENI_VETERINARA -> {
                    var so = new SOPromeniVeterinara(factory);
                    so.execute(podaci);
                    yield new ServerResponse(so.getResult(), "Veterinar je promenjen.", ResponseStatus.SUCCESS);
                }
                case Operations.OBRISI_VETERINARA -> {
                    new SOObrisiVeterinara(factory).execute(podaci);
                    yield new ServerResponse(null, "Veterinar je obrisan.", ResponseStatus.SUCCESS);
                }
                case Operations.VRATI_LISTU_SVIH_VETERINARA -> {
                    var so = new SOVratiListuSvihVeterinara(factory);
                    so.execute(null);
                    yield new ServerResponse(so.getResult(), "Lista veterinara je učitana.", ResponseStatus.SUCCESS);
                }
                case Operations.VRATI_LISTU_SVIH_ZIVOTINJA -> {
                    var so = new SOVratiListuSvihZivotinja(factory);
                    so.execute(null);
                    yield new ServerResponse(so.getResult(), "Lista životinja je učitana.", ResponseStatus.SUCCESS);
                }
                case Operations.VRATI_LISTU_SVIH_VETERINARSKIH_USLUGA -> {
                    var so = new SOVratiListuSvihVeterinarskihUsluga(factory);
                    so.execute(null);
                    yield new ServerResponse(so.getResult(), "Lista veterinarskih usluga je učitana.", ResponseStatus.SUCCESS);
                }
                case Operations.VRATI_LISTU_SVIH_STRUCNIH_KVALIFIKACIJA -> {
                    var so = new SOVratiListuSvihStrucnihKvalifikacija(factory);
                    so.execute(null);
                    yield new ServerResponse(so.getResult(), "Lista stručnih kvalifikacija je učitana.", ResponseStatus.SUCCESS);
                }
                default -> new ServerResponse(null, "Operacija nije podržana.", ResponseStatus.ERROR);
            };
        } catch (IllegalArgumentException ex) {
            return new ServerResponse(null, ex.getMessage(), ResponseStatus.ERROR);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Obrada podataka nije uspela.", ex);
            return new ServerResponse(null, "Sistem ne može da obradi zahtev.", ResponseStatus.ERROR);
        }
    }

    private static ServerResponse obradiUnos(ClientRequest req) {
        try {
            if (!(req.getParameter() instanceof IAbstractDomainObject podaci)) {
                throw new IllegalArgumentException("Nisu prosleđeni podaci za unos.");
            }
            DBConnectionFactory factory = new DBConnectionFactory();
            AbstractUnesi<?> operacija = switch (req.getOperation()) {
                case Operations.UNESI_IZVESTAJ_O_PREGLEDU -> new SOUnesiIzvestajOPregledu(factory);
                case Operations.UNESI_VETERINARA -> new SOUnesiVeterinara(factory);
                case Operations.UNESI_ZIVOTINJU -> new SOUnesiZivotinju(factory);
                case Operations.UNESI_VETERINARSKU_USLUGU -> new SOUnesiVeterinarskuUslugu(factory);
                case Operations.UNESI_VRSTU_ZIVOTINJE -> new SOUnesiVrstuZivotinje(factory);
                case Operations.UNESI_STRUCNU_KVALIFIKACIJU -> new SOUnesiStrucnuKvalifikaciju(factory);
                default -> throw new IllegalArgumentException("Nepoznata operacija unosa.");
            };
            operacija.execute(podaci);
            return new ServerResponse(operacija.getResult(), "Podaci su uneti.", ResponseStatus.SUCCESS);
        } catch (IllegalArgumentException ex) {
            return new ServerResponse(null, ex.getMessage(), ResponseStatus.ERROR);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Unos podataka nije uspeo.", ex);
            return new ServerResponse(null, "Sistem ne može da unese podatke.", ResponseStatus.ERROR);
        }
    }
}
