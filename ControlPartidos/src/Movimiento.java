
import java.time.LocalDate;



public abstract class Movimiento {

    protected double monto;

    protected LocalDate fecha;

    protected String descripcion;



    public Movimiento(double monto, LocalDate fecha, String descripcion) {

        this.monto = monto;

        this.fecha = fecha;

        this.descripcion = descripcion;

    }



    public abstract double aplicar();



    public LocalDate getFecha() {

        return fecha;

    }



    public String getDescripcion() {

        return descripcion;

    }



    public double getMonto() {

        return monto;

    }

}
