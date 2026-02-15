
import java.time.LocalDate;

import java.util.ArrayList;

import java.util.List;



public class Evento {



    private String nombre;

    private double costoTotal;

    private LocalDate fecha;

    private List<Usuario> participantes;



    public Evento(String nombre, double costoTotal, LocalDate fecha) {

        this.nombre = nombre;

        this.costoTotal = costoTotal;

        this.fecha = fecha;

        this.participantes = new ArrayList<>();

    }



    public void agregarParticipante(Usuario usuario) {

        participantes.add(usuario);

    }



    public void cobrarParticipaciones() {

        double costoPorPersona = costoTotal / participantes.size();



        for (Usuario u : participantes) {

            u.getCuenta().registrarMovimiento(

                    new CobroParticipacion(

                            costoPorPersona,

                            fecha,

                            "Participación en evento: " + nombre

                    )

            );

        }

    }

}
