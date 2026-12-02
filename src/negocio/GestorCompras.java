package negocio;

import modelo.Dinero;
import modelo.Gasto;
import modelo.ItemCompra;
import modelo.Roommate;
import java.util.ArrayList;

public class GestorCompras {
    private ArrayList<ItemCompra> listaCompras = new ArrayList<>();

    public String agregarItem(String producto, int cantidad, double precioEst, Roommate solicitante) {
        if (producto.isBlank() || cantidad <= 0 || !Dinero.esPositivo(precioEst)) {
            return "Producto, cantidad o precio invalido.";
        }
        for (ItemCompra item : listaCompras) {
            if (!item.isComprado() && item.getProducto().equalsIgnoreCase(producto)) {
                if (cantidad > Integer.MAX_VALUE - item.getCantidad()) {
                    return "La cantidad total es demasiado grande.";
                }
                item.setCantidad(item.getCantidad() + cantidad);
                return "Producto ya estaba en lista. Se sumo la cantidad a " + item.getCantidad() + " unidades.";
            }
        }
        listaCompras.add(new ItemCompra(producto, cantidad, precioEst, solicitante));
        return "Articulo agregado a la lista compartida del hogar.";
    }

    public Gasto convertirListaAGasto(double montoRealPagado, String fecha, Roommate comprador,
                                      ArrayList<Roommate> beneficiarios, GestorGastos gestorGastos) {
        double estimadoTotal = 0.0;
        boolean hayPendientes = false;

        for (ItemCompra item : listaCompras) {
            if (!item.isComprado()) {
                estimadoTotal += item.calcularSubtotal();
                hayPendientes = true;
            }
        }

        if (!hayPendientes) {
            return null;
        }

        Gasto gasto = gestorGastos.registrarGasto("Abastecimiento Lista Hogar", montoRealPagado, fecha,
                "Comida", comprador, null, beneficiarios);
        if (gasto == null) return null;
        listaCompras.forEach(ItemCompra::marcarComprado);

        double desviacion = montoRealPagado - estimadoTotal;
        System.out.println(" -> Estimado previo: $" + String.format("%.2f", estimadoTotal)
                + " | Real pagado: $" + String.format("%.2f", montoRealPagado)
                + " | Variacion: $" + String.format("%.2f", desviacion));

        return gasto;
    }

    public ArrayList<ItemCompra> getListaCompras() {
        return listaCompras;
    }
}
