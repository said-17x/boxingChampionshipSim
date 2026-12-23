import java.io.Serializable;

public class Campeonato implements Serializable {
    private static final long serialVersionUID = 1L;

    private String titulo;
    private String modalidade;
    private String local;
    private String periodo;
    private int numeroEquipas;

    public Campeonato(String titulo, String modalidade, String local, String periodo, int numeroEquipas) {
        this.titulo = titulo;
        this.modalidade = modalidade;
        this.local = local;
        this.periodo = periodo;
        this.numeroEquipas = numeroEquipas;
    }

    @Override
    public String toString() {
        return "Campeonato: " + titulo + ", Modalidade: " + modalidade + ", Local: " + local + 
               ", Período: " + periodo + ", Número de Equipas: " + numeroEquipas;
    }
}