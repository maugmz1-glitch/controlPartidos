

import java.time.LocalDate;

import java.util.ArrayList;

import java.util.List;



public class SistemaPagos {



    private List<Usuario> usuarios;

    private List<Evento> eventos;



    public SistemaPagos() {

        usuarios = new ArrayList<>();

        eventos = new ArrayList<>();

    }



    public Usuario crearUsuario(int id, String nombre) {

        Usuario usuario = new Usuario(id, nombre);

        usuarios.add(usuario);

        return usuario;

    }



    public Evento crearEvento(String nombre, double costo, LocalDate fecha) {

        Evento evento = new Evento(nombre, costo, fecha);

        eventos.add(evento);

        return evento;

    }

}
