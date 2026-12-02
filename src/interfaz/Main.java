package interfaz;

import modelo.*;
import negocio.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            ejecutar(sc);
        } catch (NoSuchElementException e) {
            System.out.println("\nFin de la entrada. Saliendo de RoomiePay.");
        }
    }

    private static void ejecutar(Scanner sc) {
        GestorPerfilesFondos mod1 = new GestorPerfilesFondos();
        GestorGastos mod2 = new GestorGastos();
        MotorBalances mod3 = new MotorBalances();
        GestorAlertasPagos mod4 = new GestorAlertasPagos();
        GestorTurnos mod5 = new GestorTurnos();
        GestorCompras mod6 = new GestorCompras();

        // Datos iniciales precargados
        mod1.registrarRoommate("172001", "Karem Quevedo", "karem@udla.edu.ec", 250.0);
        mod1.registrarRoommate("172002", "Francisco Mera", "francisco@udla.edu.ec", 220.0);
        mod1.registrarRoommate("172003", "Ahmed Salazar", "ahmed@udla.edu.ec", 200.0);
        mod1.registrarRoommate("172004", "Juan Rosero", "juan@udla.edu.ec", 230.0);
        mod1.registrarRoommate("172005", "Heckel Vega", "heckel@udla.edu.ec", 210.0);

        int opcion;
        do {
            System.out.println();
            System.out.println("====================================================");
            System.out.println("   ROOMIEPAY - GESTOR DE GASTOS Y CONVIVENCIA");
            System.out.println("====================================================");
            System.out.println("1. [Mod 1 - Karem] Registrar Roommate / Ver Perfiles");
            System.out.println("2. [Mod 1 - Karem] Crear Fondo Comun");
            System.out.println("3. [Mod 2 - Francisco] Registrar Gasto Compartido");
            System.out.println("4. [Mod 3 - Ahmed] Calcular Balances y Plan de Liquidacion");
            System.out.println("5. [Mod 4 - Juan] Ver Semaforo Presupuestario y Aprobar Pagos");
            System.out.println("6. [Mod 5 - Heckel] Asignar / Evaluar Turnos y Penalizaciones");
            System.out.println("7. [Mod 6 Extra - Karem] Lista Inteligente de Compras");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opcion: ");
            opcion = leerEntero(sc);

            switch (opcion) {
                case 1:
                    System.out.println();
                    System.out.println("--- PERFILES REGISTRADOS ---");
                    for (Roommate r : mod1.getRoommates()) {
                        System.out.println(r.mostrarInformacion());
                    }
                    System.out.print("Desea registrar otro companero? (s/n): ");
                    if (leerSiNo(sc)) {
                        System.out.print("Cedula: ");
                        String ced = sc.nextLine();
                        System.out.print("Nombre: ");
                        String nom = sc.nextLine();
                        System.out.print("Correo: ");
                        String cor = sc.nextLine();
                        System.out.print("Presupuesto Maximo ($): ");
                        double pres = leerMonto(sc);
                        if (mod1.registrarRoommate(ced, nom, cor, pres)) {
                            System.out.println("Roommate registrado con exito.");
                        } else {
                            System.out.println("Error: datos duplicados o presupuesto invalido.");
                        }
                    }
                    break;

                case 2:
                    System.out.println();
                    System.out.print("Nombre del Fondo Comun (ej. Arriendo): ");
                    String nomFondo = sc.nextLine();
                    System.out.print("Monto Meta ($): ");
                    double meta = leerMonto(sc);
                    ArrayList<Double> porcentajes = new ArrayList<>();
                    for (Roommate r : mod1.getRoommates()) {
                        System.out.print("Porcentaje para " + r.getNombre() + " (%): ");
                        porcentajes.add(leerDecimal(sc));
                    }
                    FondoComun fc = mod1.crearFondoComun(nomFondo, meta, porcentajes);
                    if (fc != null) {
                        System.out.println("Fondo creado. Saldo disponible: $" + fc.getSaldoDisponible());
                    } else {
                        System.out.println("Error: ingrese un nombre y porcentajes entre 0 y 100 que sumen 100%.");
                    }
                    break;

                case 3:
                    System.out.println();
                    System.out.print("Descripcion del gasto: ");
                    String desc = sc.nextLine();
                    System.out.print("Monto total ($): ");
                    double monto = leerMonto(sc);
                    System.out.println("Categorias disponibles: " + mod2.getCategorias());
                    System.out.print("Categoria: ");
                    String cat = sc.nextLine();

                    ArrayList<Roommate> lista = mod1.getRoommates();
                    for (int i = 0; i < lista.size(); i++) {
                        System.out.println(i + ". " + lista.get(i).getNombre());
                    }
                    System.out.print("Indice de quien pago: ");
                    int idxPagador = leerIndice(sc, lista.size(), false);

                    ArrayList<Roommate> beneficiarios = new ArrayList<>();
                    for (Roommate r : lista) {
                        System.out.print("Participa " + r.getNombre() + "? (s/n): ");
                        if (leerSiNo(sc)) {
                            beneficiarios.add(r);
                        }
                    }
                    Gasto g = mod2.registrarGasto(desc, monto, fechaActual(), cat, lista.get(idxPagador), null, beneficiarios);
                    if (g != null) {
                        System.out.println("Gasto registrado: " + g.mostrarInformacion());
                    } else {
                        System.out.println("Error: revise la descripcion, la categoria y los participantes.");
                    }
                    break;

                case 4:
                    System.out.println();
                    System.out.println("--- BALANCES GENERALES DEL MES ---");
                    for (Roommate r : mod1.getRoommates()) {
                        System.out.println(r.mostrarInformacion());
                    }
                    System.out.println("Verificacion Suma Cero: $" + mod3.verificarSumaCero(mod1.getRoommates()));
                    ArrayList<Transferencia> plan = mod3.generarPlanLiquidacion(mod1.getRoommates());
                    mod4.cargarTransferencias(plan);
                    System.out.println();
                    System.out.println("--- PLAN DE LIQUIDACION (HEURISTICA VORAZ) ---");
                    if (plan.isEmpty()) {
                        System.out.println("No hay deudas pendientes.");
                    } else {
                        for (int i = 0; i < plan.size(); i++) {
                            System.out.println(i + ". " + plan.get(i));
                        }
                    }
                    break;

                case 5:
                    System.out.println();
                    System.out.println("--- SEMAFORO DE PRESUPUESTO ---");
                    for (String rep : mod4.obtenerReportesSemaforo(mod1.getRoommates())) {
                        System.out.println(rep);
                    }
                    System.out.println();
                    System.out.println("--- TRANSFERENCIAS PENDIENTES ---");
                    mod4.cargarTransferencias(mod3.generarPlanLiquidacion(mod1.getRoommates()));
                    ArrayList<Transferencia> trans = mod4.getTransferencias();
                    if (trans.isEmpty()) System.out.println("No hay transferencias pendientes.");
                    for (int i = 0; i < trans.size(); i++) {
                        System.out.println(i + ". " + trans.get(i));
                    }
                    if (!trans.isEmpty()) {
                        System.out.print("Indice de transferencia a aprobar (-1 para omitir): ");
                        int idxT = leerIndice(sc, trans.size(), true);
                        if (idxT >= 0) {
                            System.out.print("Numero de comprobante: ");
                            String comp = sc.nextLine();
                            if (mod4.aprobarTransferencia(idxT, comp)) {
                                System.out.println("Pago confirmado. Mes listo para cierre?: " + mod4.cerrarMes());
                            } else {
                                System.out.println("Pago rechazado. Ingrese un comprobante valido.");
                            }
                        }
                    }
                    if (!mod4.getHistorial().isEmpty()) {
                        System.out.println("--- HISTORIAL DE PAGOS ---");
                        for (Transferencia pago : mod4.getHistorial()) System.out.println(pago);
                    }
                    break;

                case 6:
                    System.out.println();
                    System.out.println("1. Asignar nuevo turno | 2. Evaluar cumplimiento de turno");
                    int opT = leerEntero(sc);
                    if (opT == 1) {
                        System.out.print("Tarea (ej. Limpieza Cocina): ");
                        String tarea = sc.nextLine();
                        System.out.print("Garantia ($): ");
                        double gar = leerMonto(sc);
                        ArrayList<Roommate> rms = mod1.getRoommates();
                        for (int i = 0; i < rms.size(); i++) {
                            System.out.println(i + ". " + rms.get(i).getNombre());
                        }
                        System.out.print("Indice responsable: ");
                        int idxR = leerIndice(sc, rms.size(), false);
                        if (mod5.asignarTurno(tarea, gar, fechaActual(), rms.get(idxR))) {
                            System.out.println("Turno asignado.");
                        } else {
                            System.out.println("Error: No puede repetir la misma tarea consecutivamente.");
                        }
                    } else if (opT == 2) {
                        ArrayList<PenalizacionTurno> turnos = mod5.getTurnos();
                        for (int i = 0; i < turnos.size(); i++) {
                            System.out.println(i + ". " + turnos.get(i).mostrarInformacion());
                        }
                        if (!turnos.isEmpty()) {
                            System.out.print("Indice del turno: ");
                            int idxTurno = leerIndice(sc, turnos.size(), false);
                            System.out.print("Cumplio? (s/n): ");
                            boolean cumplio = leerSiNo(sc);
                            Roommate suplente = null;
                            if (!cumplio) {
                                System.out.print("Indice del companero que cubrio el turno (-1 si nadie): ");
                                int idxSup = leerIndice(sc, mod1.getRoommates().size(), true);
                                if (idxSup >= 0) suplente = mod1.getRoommates().get(idxSup);
                            }
                            FondoComun fondoDisp = mod1.getFondos().isEmpty() ? null : mod1.getFondos().get(0);
                            if (!cumplio && suplente == null && fondoDisp != null) {
                                System.out.print("La penalizacion se registrara como cobrada en el primer fondo. Confirmar? (s/n): ");
                                if (!leerSiNo(sc)) break;
                            }
                            if (mod5.evaluarTurno(idxTurno, cumplio, suplente, fondoDisp)) {
                                System.out.println("Turno actualizado y balance recalculado.");
                            } else {
                                System.out.println("No se pudo evaluar. Revise el estado del turno y el destino de la penalizacion.");
                            }
                        }
                    } else {
                        System.out.println("Opcion no valida.");
                    }
                    break;

                case 7:
                    System.out.println();
                    System.out.println("--- MODULO 6 (EXONERACION): LISTA INTELIGENTE DE COMPRAS ---");
                    ArrayList<Roommate> compradores = mod1.getRoommates();
                    for (ItemCompra ic : mod6.getListaCompras()) {
                        System.out.println(ic);
                    }
                    System.out.println("1. Agregar item | 2. Convertir lista comprada a gasto formal");
                    int opC = leerEntero(sc);
                    if (opC == 1) {
                        System.out.print("Producto: ");
                        String prod = sc.nextLine();
                        System.out.print("Cantidad: ");
                        int cant = leerEntero(sc);
                        System.out.print("Precio unitario estimado ($): ");
                        double est = leerMonto(sc);
                        System.out.println(mod6.agregarItem(prod, cant, est, elegirRoommate(sc, compradores)));
                    } else if (opC == 2) {
                        if (mod6.getListaCompras().stream().allMatch(ItemCompra::isComprado)) {
                            System.out.println("No hay items pendientes por comprar.");
                            break;
                        }
                        System.out.print("Monto real total pagado en tienda ($): ");
                        double real = leerMonto(sc);
                        Gasto gastoConv = mod6.convertirListaAGasto(real, fechaActual(),
                                elegirRoommate(sc, compradores), mod1.getRoommates(), mod2);
                        if (gastoConv != null) {
                            System.out.println("Lista convertida a gasto: " + gastoConv.mostrarInformacion());
                        } else {
                            System.out.println("No hay items pendientes por comprar.");
                        }
                    } else {
                        System.out.println("Opcion no valida.");
                    }
                    break;

                case 0:
                    System.out.println("Saliendo de RoomiePay...");
                    break;

                default:
                    System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);

    }

    private static Roommate elegirRoommate(Scanner sc, ArrayList<Roommate> personas) {
        for (int i = 0; i < personas.size(); i++) {
            System.out.println(i + ". " + personas.get(i).getNombre());
        }
        System.out.print("Indice de la persona: ");
        return personas.get(leerIndice(sc, personas.size(), false));
    }

    private static int leerEntero(Scanner sc) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Ingrese un numero entero: ");
            }
        }
    }

    private static int leerIndice(Scanner sc, int cantidad, boolean permiteOmitir) {
        int minimo = permiteOmitir ? -1 : 0;
        while (true) {
            int indice = leerEntero(sc);
            if (indice >= minimo && indice < cantidad) return indice;
            System.out.printf("Ingrese un indice entre %d y %d: ", minimo, cantidad - 1);
        }
    }

    private static double leerDecimal(Scanner sc) {
        while (true) {
            String entrada = sc.nextLine().trim().replace(',', '.');
            if (entrada.matches("[+-]?[0-9]+(\\.[0-9]+)?")) {
                double valor = Double.parseDouble(entrada);
                if (Double.isFinite(valor)) return valor;
            }
            System.out.print("Ingrese un numero con punto o coma decimal: ");
        }
    }

    private static double leerMonto(Scanner sc) {
        while (true) {
            double monto = leerDecimal(sc);
            if (Dinero.esPositivo(monto)) return monto;
            System.out.print("Ingrese un monto positivo, de hasta 1.000.000.000, en unidades y centavos: ");
        }
    }

    private static boolean leerSiNo(Scanner sc) {
        while (true) {
            String respuesta = sc.nextLine().trim();
            if (respuesta.equalsIgnoreCase("s")) return true;
            if (respuesta.equalsIgnoreCase("n")) return false;
            System.out.print("Responda s o n: ");
        }
    }

    private static String fechaActual() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/uuuu"));
    }
}
