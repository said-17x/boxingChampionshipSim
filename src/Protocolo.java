import java.io.ObjectInputFilter;

/** O que o cliente e o servidor combinam: a porta, e só objetos por uma ligação (mensagens de chat são String). */
public final class Protocolo {
    public static final String SERVIDOR = "localhost"; // troque pelo IP do servidor se estiver noutro computador
    public static final int PORTA = 1234;

    /** Primeira coisa que um cliente de chat envia, para passar a receber as mensagens dos outros. */
    public static final String ENTRAR_NO_CHAT = "ENTRAR_NO_CHAT";

    /** Só aceita as classes desta aplicação. Ler qualquer objeto vindo da rede é perigoso em Java. */
    public static final ObjectInputFilter FILTRO =
            ObjectInputFilter.Config.createFilter("maxbytes=100000;maxdepth=5;Jogador;Clube;Campeonato;Arbitro;!*");

    private Protocolo() {
    }
}
