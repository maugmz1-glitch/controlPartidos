
import java.time.LocalDate;

public class PagoAnticipado extends Movimiento {



    public PagoAnticipado(double monto, LocalDate fecha, String descripcion) {

        super(monto, fecha, descripcion);

    }



    @Override

    public double aplicar() {

        return monto; // suma al saldo

    }

}



