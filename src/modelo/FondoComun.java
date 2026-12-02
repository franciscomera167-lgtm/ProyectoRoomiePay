package modelo;

import java.util.ArrayList;

public class FondoComun {
    private String nombre;
    private double montoMeta;
    private long saldoEnCentavos;
    private ArrayList<Roommate> integrantes;

    public FondoComun(String nombre, double montoMeta) {
        this.nombre = nombre;
        this.montoMeta = montoMeta;
        this.integrantes = new ArrayList<>();
    }

    public double calcularCuota(double porcentaje) {
        return Math.round((montoMeta * (porcentaje / 100.0)) * 100.0) / 100.0;
    }

    public void depositar(double monto) {
        if (Dinero.esPositivo(monto)) {
            this.saldoEnCentavos += Dinero.aCentavos(monto);
        }
    }

    public boolean descontar(double monto) {
        long centavos = Dinero.aCentavos(monto);
        if (Dinero.esPositivo(monto) && saldoEnCentavos >= centavos) {
            saldoEnCentavos -= centavos;
            return true;
        }
        return false;
    }

    public String getNombre() { return nombre; }
    public double getMontoMeta() { return montoMeta; }
    public double getSaldoDisponible() { return saldoEnCentavos / 100.0; }
    public ArrayList<Roommate> getIntegrantes() { return integrantes; }
}
