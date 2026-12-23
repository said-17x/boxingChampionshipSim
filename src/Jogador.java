import java.io.Serializable;

public class Jogador implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private int idade;
    private String modalidade;
    private String categoria;
    private int anosNoClube;
    private int numeroJogosNacionais; 
    private int numeroJogosInternacionais;
    private int vitorias; 

    public Jogador(String nome, int idade, String modalidade, String categoria, int anosNoClube, 
                   int numeroJogosNacionais, int numeroJogosInternacionais, int vitorias) {
        this.nome = nome;
        this.idade = idade;
        this.modalidade = modalidade;
        this.categoria = categoria;
        this.anosNoClube = anosNoClube;
        this.numeroJogosNacionais = numeroJogosNacionais; 
        this.numeroJogosInternacionais = numeroJogosInternacionais; 
        this.vitorias = vitorias; 
    }

    @Override
    public String toString() {
        return "Jogador: " + nome + ", Idade: " + idade + ", Modalidade: " + modalidade +
               ", Categoria: " + categoria + ", Anos no Clube: " + anosNoClube +
               ", Jogos Nacionais: " + numeroJogosNacionais + ", Jogos Internacionais: " + numeroJogosInternacionais +
               ", Vitórias: " + vitorias; 
    }
}