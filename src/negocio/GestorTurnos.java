package negocio;

import modelo.Dinero;
import modelo.FondoComun;
import modelo.PenalizacionTurno;
import modelo.Roommate;
import java.util.ArrayList;

public class GestorTurnos {
    private ArrayList<PenalizacionTurno> turnos = new ArrayList<>();
    private int contadorTurno = 100;

    public boolean asignarTurno(String tarea, double garantia, String fecha, Roommate responsable) {
        if (tarea.isBlank() || !Dinero.esPositivo(garantia) || responsable == null) return false;
        if (!turnos.isEmpty()) {
            PenalizacionTurno ultimo = turnos.get(turnos.size() - 1);
            if (ultimo.getDescripcion().equalsIgnoreCase(tarea) &&
                    ultimo.getResponsable().getCedula().equals(responsable.getCedula())) {
                return false;
            }
        }
        turnos.add(new PenalizacionTurno(contadorTurno++, tarea, garantia, fecha, responsable));
        return true;
    }

    public boolean evaluarTurno(int indice, boolean cumplido, Roommate suplente, FondoComun fondoDestino) {
        if (indice < 0 || indice >= turnos.size()) return false;
        PenalizacionTurno turno = turnos.get(indice);
        if (turno.isEvaluado() || (!cumplido && suplente == turno.getResponsable())
                || (!cumplido && suplente == null && fondoDestino == null)) return false;
        turno.registrarCumplimiento(cumplido, suplente);
        if (!cumplido && suplente == null && fondoDestino != null) {
            // El abono al fondo se registra como cobrado en el momento de evaluar.
            Roommate responsable = turno.getResponsable();
            responsable.setTotalPagado(responsable.getTotalPagado() + turno.getMonto());
            fondoDestino.depositar(turno.getMonto());
        }
        return true;
    }

    public ArrayList<PenalizacionTurno> getTurnos() { return turnos; }
}

