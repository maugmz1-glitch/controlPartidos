package model;

/**
 * Representa un gol anotado en un partido.
 */
public class Gol {
    private int id;
    private int partidoId;
    private Integer usuarioId;  // nullable si es gol en contra o anónimo
    private int minuto;
    private boolean esLocal;

    public Gol(int partidoId, int minuto, boolean esLocal) {
        this.partidoId = partidoId;
        this.minuto = minuto;
        this.esLocal = esLocal;
    }

    public Gol(int id, int partidoId, Integer usuarioId, int minuto, boolean esLocal) {
        this.id = id;
        this.partidoId = partidoId;
        this.usuarioId = usuarioId;
        this.minuto = minuto;
        this.esLocal = esLocal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPartidoId() { return partidoId; }
    public void setPartidoId(int partidoId) { this.partidoId = partidoId; }

    public Integer getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Integer usuarioId) { this.usuarioId = usuarioId; }

    public int getMinuto() { return minuto; }
    public void setMinuto(int minuto) { this.minuto = minuto; }

    public boolean isEsLocal() { return esLocal; }
    public void setEsLocal(boolean esLocal) { this.esLocal = esLocal; }
}
