package model;

import java.time.LocalDate;

/**
 * Representa un partido con control de goles y jugadores.
 */
public class Partido {
    private int id;
    private String nombre;
    private LocalDate fecha;
    private double costoTotal;
    private int golesLocal;
    private int golesVisitante;
    private int cantidadJugadores;
    private String equipoLocal;
    private String equipoVisitante;

    public Partido(String nombre, LocalDate fecha) {
        this.nombre = nombre;
        this.fecha = fecha;
        this.golesLocal = 0;
        this.golesVisitante = 0;
        this.cantidadJugadores = 0;
    }

    public Partido(int id, String nombre, LocalDate fecha, double costoTotal,
                   int golesLocal, int golesVisitante, int cantidadJugadores,
                   String equipoLocal, String equipoVisitante) {
        this.id = id;
        this.nombre = nombre;
        this.fecha = fecha;
        this.costoTotal = costoTotal;
        this.golesLocal = golesLocal;
        this.golesVisitante = golesVisitante;
        this.cantidadJugadores = cantidadJugadores;
        this.equipoLocal = equipoLocal;
        this.equipoVisitante = equipoVisitante;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public double getCostoTotal() { return costoTotal; }
    public void setCostoTotal(double costoTotal) { this.costoTotal = costoTotal; }

    public int getGolesLocal() { return golesLocal; }
    public void setGolesLocal(int golesLocal) { this.golesLocal = golesLocal; }

    public int getGolesVisitante() { return golesVisitante; }
    public void setGolesVisitante(int golesVisitante) { this.golesVisitante = golesVisitante; }

    public int getCantidadJugadores() { return cantidadJugadores; }
    public void setCantidadJugadores(int cantidadJugadores) { this.cantidadJugadores = cantidadJugadores; }

    public String getEquipoLocal() { return equipoLocal; }
    public void setEquipoLocal(String equipoLocal) { this.equipoLocal = equipoLocal; }

    public String getEquipoVisitante() { return equipoVisitante; }
    public void setEquipoVisitante(String equipoVisitante) { this.equipoVisitante = equipoVisitante; }

    public int getTotalGoles() {
        return golesLocal + golesVisitante;
    }

    @Override
    public String toString() {
        return String.format("Partido{id=%d, %s vs %s, %s, resultado %d-%d, jugadores=%d}",
                id, equipoLocal != null ? equipoLocal : "Local",
                equipoVisitante != null ? equipoVisitante : "Visitante",
                fecha, golesLocal, golesVisitante, cantidadJugadores);
    }
}
