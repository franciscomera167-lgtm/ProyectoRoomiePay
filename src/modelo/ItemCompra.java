package modelo;

public class ItemCompra {
    private String producto;
    private int cantidad;
    private double precioEstimado;
    private boolean comprado;
    private Roommate solicitante;

    public ItemCompra(String producto, int cantidad, double precioEstimado, Roommate solicitante) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioEstimado = precioEstimado;
        this.comprado = false;
        this.solicitante = solicitante;
    }

    public double calcularSubtotal() {
        return cantidad * precioEstimado;
    }

    public void marcarComprado() {
        this.comprado = true;
    }

    @Override
    public String toString() {
        String est = comprado ? "COMPRADO" : "POR_COMPRAR";
        return String.format("%s (x%d) | Est: $%.2f | Solicito: %s | Estado: %s",
                producto, cantidad, calcularSubtotal(), solicitante.getNombre(), est);
    }

    public String getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public double getPrecioEstimado() { return precioEstimado; }
    public boolean isComprado() { return comprado; }
    public Roommate getSolicitante() { return solicitante; }
}