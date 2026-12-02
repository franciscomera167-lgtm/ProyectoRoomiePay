package negocio;

import modelo.Roommate;
import modelo.Transferencia;
import java.util.ArrayList;

public class MotorBalances {

    public double verificarSumaCero(ArrayList<Roommate> roommates) {
        long suma = 0;
        for (Roommate r : roommates) {
            suma += r.saldoEnCentavos();
        }
        return suma / 100.0;
    }

    public ArrayList<Transferencia> generarPlanLiquidacion(ArrayList<Roommate> roommates) {
        ArrayList<Transferencia> plan = new ArrayList<>();
        ArrayList<Roommate> deudores = new ArrayList<>();
        ArrayList<Roommate> acreedores = new ArrayList<>();
        ArrayList<Long> saldosDeudores = new ArrayList<>();
        ArrayList<Long> saldosAcreedores = new ArrayList<>();

        for (Roommate r : roommates) {
            long s = r.saldoEnCentavos();
            if (s < 0) {
                deudores.add(r);
                saldosDeudores.add(Math.abs(s));
            } else if (s > 0) {
                acreedores.add(r);
                saldosAcreedores.add(s);
            }
        }

        while (!deudores.isEmpty() && !acreedores.isEmpty()) {
            int idxMaxDeudor = 0;
            for (int i = 1; i < saldosDeudores.size(); i++) {
                if (saldosDeudores.get(i) > saldosDeudores.get(idxMaxDeudor)) idxMaxDeudor = i;
            }

            int idxMaxAcreedor = 0;
            for (int i = 1; i < saldosAcreedores.size(); i++) {
                if (saldosAcreedores.get(i) > saldosAcreedores.get(idxMaxAcreedor)) idxMaxAcreedor = i;
            }

            long deuda = saldosDeudores.get(idxMaxDeudor);
            long credito = saldosAcreedores.get(idxMaxAcreedor);
            long montoTransferir = Math.min(deuda, credito);

            plan.add(new Transferencia(deudores.get(idxMaxDeudor), acreedores.get(idxMaxAcreedor), montoTransferir / 100.0));

            long nuevaDeuda = deuda - montoTransferir;
            long nuevoCredito = credito - montoTransferir;

            if (nuevaDeuda == 0) {
                deudores.remove(idxMaxDeudor);
                saldosDeudores.remove(idxMaxDeudor);
            } else {
                saldosDeudores.set(idxMaxDeudor, nuevaDeuda);
            }

            if (nuevoCredito == 0) {
                acreedores.remove(idxMaxAcreedor);
                saldosAcreedores.remove(idxMaxAcreedor);
            } else {
                saldosAcreedores.set(idxMaxAcreedor, nuevoCredito);
            }
        }
        return plan;
    }
}
