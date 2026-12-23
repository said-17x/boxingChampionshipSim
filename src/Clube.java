import java.io.Serializable;

public class Clube implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String localizacao;
    private String presidente;
    private String treinadorPrincipal;

    public Clube(String nome, String localizacao, String presidente, String treinadorPrincipal) {
        this.nome = nome;
        this.localizacao = localizacao;
        this.presidente = presidente;
        this.treinadorPrincipal = treinadorPrincipal;
    }

    @Override
    public String toString() {
        return "Clube: " + nome + ", Localização: " + localizacao + ", Presidente: " + presidente +
               ", Treinador Principal: " + treinadorPrincipal;
    }
}