import java.io.Serializable;

public class Arbitro implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private int idade;
    private String modalidade;
    private int anosExperiencia;

    public Arbitro(String nome, int idade, String modalidade, int anosExperiencia) {
        this.nome = nome;
        this.idade = idade;
        this.modalidade = modalidade;
        this.anosExperiencia = anosExperiencia;
    }

    @Override
    public String toString() {
        return "Árbitro: " + nome + ", Idade: " + idade + ", Modalidade: " + modalidade +
               ", Anos de Experiência: " + anosExperiencia;
    }
}