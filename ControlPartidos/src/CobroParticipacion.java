
import java.time.LocalDate;

public class CobroParticipacion extends Movimiento {



    public CobroParticipacion(double monto, LocalDate fecha, String descripcion) {

        super(monto, fecha, descripcion);

    }



    @Override

    public double aplicar() {

        return -monto; // descuenta del saldo

    }

}
