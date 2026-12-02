package negocio;

import modelo.Dinero;
import modelo.Roommate;
import modelo.Transferencia;
import java.util.ArrayList;

public class GestorAlertasPagos {
    private ArrayList<Transferencia> transferencias = new ArrayList<>();

    private final ArrayList<Transferencia> historial = new ArrayList<>();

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
        long centavos = Dinero.aCentavos(t.getMonto());
        if ("PAGADO".equals(t.getEstado()) || t.getDeudor().saldoEnCentavos() > -centavos
                || t.getAcreedor().saldoEnCentavos() < centavos) {
            return false;
        }
        t.confirmarPago(comprobante.trim());
        historial.add(t);
        return true;
    }

    public boolean cerrarMes() {
        if (transferencias.isEmpty()) return true;
        for (Transferencia t : transferencias) {
            if (!t.getEstado().equals("PAGADO")) return false;
        }
        return true;
    }

    public ArrayList<Transferencia> getHistorial() { return new ArrayList<>(historial); }

    public ArrayList<Transferencia> getTransferencias() { return transferencias; }
}
