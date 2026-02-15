
import java.util.ArrayList;

import java.util.List;



public class Cuenta {



    private double saldo;

    private List<Movimiento> movimientos;



    public Cuenta() {

        this.saldo = 0;

        this.movimientos = new ArrayList<>();

    }



    public void registrarMovimiento(Movimiento movimiento) {

        saldo += movimiento.aplicar();

        movimientos.add(movimiento);

    }



    public double getSaldo() {

        return saldo;

    }



    public void mostrarHistorial() {

        for (Movimiento m : movimientos) {

            System.out.println(

                    m.getFecha() + " | " +

                            m.getDescripcion() + " | " +

                            m.getMonto()

            );

        }

        System.out.println("Saldo: " + saldo);

    }

}
