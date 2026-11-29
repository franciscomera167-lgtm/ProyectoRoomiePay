package interfaz;

import modelo.*;
import negocio.*;

import java.util.ArrayList;
import java.util.Scanner;

public class MainConsola {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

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
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    System.out.println();
                    System.out.println("--- PERFILES REGISTRADOS ---");
                    for (Roommate r : mod1.getRoommates()) {
                        System.out.println(r.mostrarInformacion());
                    }
                    System.out.print("Desea registrar otro companero? (s/n): ");
                    if (sc.nextLine().equalsIgnoreCase("s")) {
                        System.out.print("Cedula: ");
                        String ced = sc.nextLine();
                        System.out.print("Nombre: ");
                        String nom = sc.nextLine();
                        System.out.print("Correo: ");
                        String cor = sc.nextLine();
                        System.out.print("Presupuesto Maximo ($): ");
                        double pres = sc.nextDouble();
                        sc.nextLine();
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
                    double meta = sc.nextDouble();
                    ArrayList<Double> porcentajes = new ArrayList<>();
                    for (Roommate r : mod1.getRoommates()) {
                        System.out.print("Porcentaje para " + r.getNombre() + " (%): ");
                        porcentajes.add(sc.nextDouble());
                    }
                    sc.nextLine();
                    FondoComun fc = mod1.crearFondoComun(nomFondo, meta, porcentajes);
                    if (fc != null) {
                        System.out.println("Fondo creado. Saldo disponible: $" + fc.getSaldoDisponible());
                    } else {
                        System.out.println("Error: La suma de porcentajes debe ser exactamente 100%.");
                    }
                    break;

                case 3:
                    System.out.println();
                    System.out.print("Descripcion del gasto: ");
                    String desc = sc.nextLine();
                    System.out.print("Monto total ($): ");
                    double monto = sc.nextDouble();
                    sc.nextLine();
                    System.out.println("Categorias disponibles: " + mod2.getCategorias());
                    System.out.print("Categoria: ");
                    String cat = sc.nextLine();

                    ArrayList<Roommate> lista = mod1.getRoommates();
                    for (int i = 0; i < lista.size(); i++) {
                        System.out.println(i + ". " + lista.get(i).getNombre());
                    }
                    System.out.print("Indice de quien pago: ");
                    int idxPagador = sc.nextInt();
                    sc.nextLine();

                    ArrayList<Roommate> beneficiarios = new ArrayList<>();
                    for (Roommate r : lista) {
                        System.out.print("Participa " + r.getNombre() + "? (s/n): ");
                        if (sc.nextLine().equalsIgnoreCase("s")) {
                            beneficiarios.add(r);
                        }
                    }
                    Gasto g = mod2.registrarGasto(desc, monto, "26/11/2026", cat, lista.get(idxPagador), null, beneficiarios);
                    if (g != null) {
                        System.out.println("Gasto registrado: " + g.mostrarInformacion());
                    } else {
                        System.out.println("Error al registrar gasto.");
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
                    ArrayList<Transferencia> trans = mod4.getTransferencias();
                    for (int i = 0; i < trans.size(); i++) {
                        System.out.println(i + ". " + trans.get(i));
                    }
                    if (!trans.isEmpty()) {
                        System.out.print("Indice de transferencia a aprobar (-1 para omitir): ");
                        int idxT = sc.nextInt();
                        sc.nextLine();
                        if (idxT >= 0) {
                            System.out.print("Numero de comprobante: ");
                            String comp = sc.nextLine();
                            if (mod4.aprobarTransferencia(idxT, comp)) {
                                System.out.println("Pago confirmado. Mes listo para cierre?: " + mod4.cerrarMes());
                            }
                        }
                    }
                    break;

                case 6:
                    System.out.println();
                    System.out.println("1. Asignar nuevo turno | 2. Evaluar cumplimiento de turno");
                    int opT = sc.nextInt();
                    sc.nextLine();
                    if (opT == 1) {
                        System.out.print("Tarea (ej. Limpieza Cocina): ");
                        String tarea = sc.nextLine();
                        System.out.print("Garantia ($): ");
                        double gar = sc.nextDouble();
                        ArrayList<Roommate> rms = mod1.getRoommates();
                        for (int i = 0; i < rms.size(); i++) {
                            System.out.println(i + ". " + rms.get(i).getNombre());
                        }
                        System.out.print("Indice responsable: ");
                        int idxR = sc.nextInt();
                        sc.nextLine();
                        if (mod5.asignarTurno(tarea, gar, "26/11/2026", rms.get(idxR))) {
                            System.out.println("Turno asignado.");
                        } else {
                            System.out.println("Error: No puede repetir la misma tarea consecutivamente.");
                        }
                    } else {
                        ArrayList<PenalizacionTurno> turnos = mod5.getTurnos();
                        for (int i = 0; i < turnos.size(); i++) {
                            System.out.println(i + ". " + turnos.get(i).mostrarInformacion());
                        }
                        if (!turnos.isEmpty()) {
                            System.out.print("Indice del turno: ");
                            int idxTurno = sc.nextInt();
                            sc.nextLine();
                            System.out.print("Cumplio? (s/n): ");
                            boolean cumplio = sc.nextLine().equalsIgnoreCase("s");
                            Roommate suplente = null;
                            if (!cumplio) {
                                System.out.print("Indice del companero que cubrio el turno (-1 si nadie): ");
                                int idxSup = sc.nextInt();
                                sc.nextLine();
                                if (idxSup >= 0) suplente = mod1.getRoommates().get(idxSup);
                            }
                            FondoComun fondoDisp = mod1.getFondos().isEmpty() ? null : mod1.getFondos().get(0);
                            mod5.evaluarTurno(idxTurno, cumplio, suplente, fondoDisp);
                            System.out.println("Turno actualizado y balance recalculado.");
                        }
                    }
                    break;

                case 7:
                    System.out.println();
                    System.out.println("--- MODULO 6 (EXONERACION): LISTA INTELIGENTE DE COMPRAS ---");
                    for (ItemCompra ic : mod6.getListaCompras()) {
                        System.out.println(ic);
                    }
                    System.out.println("1. Agregar item | 2. Convertir lista comprada a gasto formal");
                    int opC = sc.nextInt();
                    sc.nextLine();
                    if (opC == 1) {
                        System.out.print("Producto: ");
                        String prod = sc.nextLine();
                        System.out.print("Cantidad: ");
                        int cant = sc.nextInt();
                        System.out.print("Precio unitario estimado ($): ");
                        double est = sc.nextDouble();
                        sc.nextLine();
                        System.out.println(mod6.agregarItem(prod, cant, est, mod1.getRoommates().get(0)));
                    } else if (opC == 2) {
                        System.out.print("Monto real total pagado en tienda ($): ");
                        double real = sc.nextDouble();
                        sc.nextLine();
                        Gasto gastoConv = mod6.convertirListaAGasto(real, "26/11/2026",
                                mod1.getRoommates().get(0), mod1.getRoommates(), mod2);
                        if (gastoConv != null) {
                            System.out.println("Lista convertida a gasto: " + gastoConv.mostrarInformacion());
                        } else {
                            System.out.println("No hay items pendientes por comprar.");
                        }
                    }
                    break;

                case 0:
                    System.out.println("Saliendo de RoomiePay...");
                    break;

                default:
                    System.out.println("Opcion no valida.");
            }
        } while (opcion != 0);

        sc.close();
    }
}
