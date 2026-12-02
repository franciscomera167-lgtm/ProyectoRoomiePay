package negocio;

import modelo.Dinero;
import modelo.FondoComun;
import modelo.Roommate;
import java.util.ArrayList;

public class GestorPerfilesFondos {
    private ArrayList<Roommate> roommates = new ArrayList<>();
    private ArrayList<FondoComun> fondos = new ArrayList<>();

    public boolean registrarRoommate(String cedula, String nombre, String correo, double presupuesto) {
        if (!Dinero.esPositivo(presupuesto) || cedula.isBlank() || nombre.isBlank() || correo.isBlank()) return false;
        for (Roommate r : roommates) {
            if (r.getCedula().equals(cedula) || r.getCorreo().equalsIgnoreCase(correo)) {
                return false;
            }
        }
        roommates.add(new Roommate(cedula, nombre, correo, presupuesto));
        return true;
    }

    public Roommate buscarPorCedula(String cedula) {
        for (Roommate r : roommates) {
            if (r.getCedula().equals(cedula)) return r;
        }
        return null;
    }

    public FondoComun crearFondoComun(String nombre, double meta, ArrayList<Double> porcentajes) {
        if (nombre.isBlank() || !Dinero.esPositivo(meta) || porcentajes.size() != roommates.size()) return null;
        double suma = 0;
        for (double p : porcentajes) {
            if (!Double.isFinite(p) || p < 0 || p > 100) return null;
            suma += p;
        }
        if (Math.abs(suma - 100.0) > 0.000001) return null;
        FondoComun fondo = new FondoComun(nombre, meta);
        long metaEnCentavos = Dinero.aCentavos(meta);
        long depositado = 0;
        double acumulado = 0;
        for (int i = 0; i < roommates.size(); i++) {
            fondo.getIntegrantes().add(roommates.get(i));
            acumulado += porcentajes.get(i);
            long aporteAcumulado = i == roommates.size() - 1 ? metaEnCentavos
                    : Math.min(metaEnCentavos, Math.round(metaEnCentavos * acumulado / 100));
            fondo.depositar((aporteAcumulado - depositado) / 100.0);
            depositado = aporteAcumulado;
        }
        fondos.add(fondo);
        return fondo;
    }

    public ArrayList<Roommate> getRoommates() { return roommates; }
    public ArrayList<FondoComun> getFondos() { return fondos; }
}
