package modelo;

public class PenalizacionTurno extends Movimiento {
    private String nombreTarea;
    private Roommate responsable;
    private Roommate suplente;
    private boolean cumplido;
    private boolean evaluado;

    public PenalizacionTurno(int id, String descripcion, double monto, String fecha, Roommate responsable) {
        super(id, descripcion, monto, fecha);
        this.nombreTarea = descripcion;
        this.responsable = responsable;
        this.cumplido = false;
    }

    public void registrarCumplimiento(boolean cumplido, Roommate suplente) {
        if (evaluado) return;
        this.evaluado = true;
        this.cumplido = cumplido;
        this.suplente = suplente;
        if (!cumplido) {
            aplicarBalance();
        }
    }

    @Override
    public void aplicarBalance() {
        if (!cumplido && responsable != null) {
            responsable.setTotalConsumido(responsable.getTotalConsumido() + monto);
            if (suplente != null) {
                suplente.setTotalPagado(suplente.getTotalPagado() + monto);
            }
        }
    }

    @Override
    public String mostrarInformacion() {
        String estado = !evaluado ? "PENDIENTE" : cumplido ? "CUMPLIDO" : "PENALIZADO ($" + String.format("%.2f", monto) + ")";
        return super.mostrarInformacion() + " | Tarea: " + nombreTarea + " | Responsable: " + responsable.getNombre() + " | Estado: " + estado;
    }

    public boolean isEvaluado() { return evaluado; }
    public boolean isCumplido() { return cumplido; }
    public Roommate getResponsable() { return responsable; }
    public Roommate getSuplente() { return suplente; }
}

