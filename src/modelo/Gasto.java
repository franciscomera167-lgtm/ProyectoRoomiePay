package modelo;

import java.util.ArrayList;

public class Gasto extends Movimiento {
    private String categoria;
    private Roommate pagador;
    private ArrayList<Roommate> beneficiarios;

    public Gasto(int id, String descripcion, double monto, String fecha, String categoria, Roommate pagador) {
        super(id, descripcion, monto, fecha);
        this.categoria = categoria;
        this.pagador = pagador;
        this.beneficiarios = new ArrayList<>();
    }

    public void agregarBeneficiario(Roommate r) {
        if (r != null && !beneficiarios.contains(r)) {
            beneficiarios.add(r);
        }
    }

    public double calcularPorPersona() {
        if (beneficiarios.isEmpty()) return 0.0;
        return monto / beneficiarios.size();
    }

    @Override
    public void aplicarBalance() {
        if (beneficiarios.isEmpty()) return;
        if (pagador != null) {
            pagador.setTotalPagado(pagador.getTotalPagado() + monto);
        }
        long centavos = Dinero.aCentavos(monto);
        long cuota = centavos / beneficiarios.size();
        long residuo = centavos % beneficiarios.size();
        for (int i = 0; i < beneficiarios.size(); i++) {
            Roommate beneficiario = beneficiarios.get(i);
            long parte = cuota + (i < residuo ? 1 : 0);
            double importe = parte / 100.0;
            beneficiario.setTotalConsumido(beneficiario.getTotalConsumido() + importe);
            if (pagador == null) {
                beneficiario.setTotalPagado(beneficiario.getTotalPagado() + importe);
            }
        }
    }

    @Override
    public String mostrarInformacion() {
        String nombrePagador = (pagador != null) ? pagador.getNombre() : "Fondo Comun";
        return super.mostrarInformacion() + String.format(" | Cat: %s | Pago: %s | Beneficiarios: %d ($%.2f en promedio)",
                categoria, nombrePagador, beneficiarios.size(), calcularPorPersona());
    }
}
