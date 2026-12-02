package modelo;

public final class Dinero {
    private Dinero() {}

    public static boolean esPositivo(double monto) {
        return Double.isFinite(monto) && monto >= 0.01 && monto <= 1_000_000_000
                && Math.abs(monto - aCentavos(monto) / 100.0) < 0.0000001;
    }

    public static long aCentavos(double monto) {
        return Math.round(monto * 100);
    }
}
