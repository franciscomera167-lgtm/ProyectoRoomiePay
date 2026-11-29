package negocio;

import modelo.Roommate;
import modelo.Transferencia;
import java.util.ArrayList;

public class GestorAlertasPagos {
    private ArrayList<Transferencia> transferencias = new ArrayList<>();

    public void cargarTransferencias(ArrayList<Transferencia> nuevas) {
        this.transferencias = nuevas;
    }

    public ArrayList<String> obtenerReportesSemaforo(ArrayList<Roommate> roommates) {
        ArrayList<String> reportes = new ArrayList<>();
        for (Roommate r : roommates) {
            reportes.add(r.getNombre() + " -> " + r.verificarSemaforo());
        }
        return reportes;
    }

    public boolean aprobarTransferencia(int indice, String comprobante) {
        if (indice < 0 || indice >= transferencias.size() || comprobante == null || comprobante.trim().isEmpty()) {
            return false;
        }
        Transferencia t = transferencias.get(indice);
        t.registrarComprobante(comprobante);
        t.confirmarPago(comprobante);
        return true;
    }

    public boolean cerrarMes() {
        if (transferencias.isEmpty()) return true;
        for (Transferencia t : transferencias) {
            if (!t.getEstado().equals("PAGADO")) return false;
        }
        return true;
    }

    public ArrayList<Transferencia> getTransferencias() { return transferencias; }
}