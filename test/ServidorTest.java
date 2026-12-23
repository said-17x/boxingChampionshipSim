import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Testes sem bibliotecas: java -cp bin ServidorTest */
public class ServidorTest {
    private static int feitos = 0;

    static void igual(Object esperado, Object obtido, String o) {
        feitos++;
        if (!esperado.equals(obtido)) throw new AssertionError(o + ": esperado " + esperado + ", obtido " + obtido);
    }

    static String proxima(BlockingQueue<String> fila) throws InterruptedException {
        String m = fila.poll(3, TimeUnit.SECONDS);
        return m == null ? "(nada)" : m;
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("boxe");
        BlockingQueue<String> chatServidor = new LinkedBlockingQueue<>(), log = new LinkedBlockingQueue<>();
        Servidor servidor = new Servidor(pasta, log::add, chatServidor::add);
        servidor.iniciar(0);
        int porta = servidor.porta();

        // cada tipo de registo vai para o seu ficheiro, com acentos
        igual(true, Cliente.registar("localhost", porta, new Clube("Águias", "Maputo", "João", "Inês")), "clube guardado");
        igual(true, Cliente.registar("localhost", porta, new Jogador("Zé", 20, "Boxe", "Senior", 2, 5, 1, 4)), "jogador guardado");
        igual(true, Cliente.registar("localhost", porta, new Campeonato("Taça", "Boxe", "Beira", "2 meses", 8)), "campeonato guardado");
        igual(true, Cliente.registar("localhost", porta, new Arbitro("Ana", 40, "Boxe", 9)), "árbitro guardado");
        igual(List.of("Clube: Águias, Localização: Maputo, Presidente: João, Treinador Principal: Inês"), Files.readAllLines(pasta.resolve("clubes.txt")), "clubes.txt");
        igual(1, Files.readAllLines(pasta.resolve("jogadores.txt")).size(), "jogadores.txt");

        // vinte registos ao mesmo tempo
        igual(20L, IntStream.range(0, 20).parallel().filter(i -> {
            try {
                return Cliente.registar("localhost", porta, new Arbitro("A" + i, 30, "Boxe", 1));
            } catch (IOException e) {
                return false;
            }
        }).count(), "registos simultâneos");
        igual(21, Files.readAllLines(pasta.resolve("arbitros.txt")).stream().collect(Collectors.toSet()).size(), "nenhum perdido");

        // chat entre dois clientes e o servidor
        BlockingQueue<String> um = new LinkedBlockingQueue<>(), dois = new LinkedBlockingQueue<>();
        CountDownLatch fim = new CountDownLatch(2);
        Cliente.Chat a = new Cliente.Chat("localhost", porta, um::add, fim::countDown);
        Cliente.Chat b = new Cliente.Chat("localhost", porta, dois::add, fim::countDown);
        List<String> entradas = new ArrayList<>();
        while (entradas.size() < 2) {
            String linha = proxima(log);
            if (linha.equals("(nada)")) throw new AssertionError("os clientes não entraram no chat");
            if (linha.startsWith("Cliente no chat")) entradas.add(linha);
        }
        a.enviar("Olá a todos");
        igual("127.0.0.1: Olá a todos", proxima(chatServidor), "o servidor vê a mensagem");
        igual("127.0.0.1: Olá a todos", proxima(dois), "o outro cliente recebe");
        servidor.enviarDoServidor("Bem-vindos");
        igual("Servidor: Bem-vindos", proxima(um), "quem enviou não recebe a sua, só a do servidor");
        igual("Servidor: Bem-vindos", proxima(dois), "todos recebem a do servidor");

        // uma classe que não é da aplicação é recusada e o servidor continua a funcionar
        try (Socket s = new Socket("localhost", porta)) {
            String resposta = "recusado";
            try {
                ObjectOutputStream saida = new ObjectOutputStream(s.getOutputStream());
                saida.writeObject(new java.util.HashMap<>(java.util.Map.of("a", "b")));
                saida.flush();
                resposta = "" + new ObjectInputStream(s.getInputStream()).readObject();
            } catch (IOException e) {
                // a ligação foi fechada, como devia
            }
            igual("recusado", resposta, "objeto desconhecido");
        }
        igual(true, Cliente.registar("localhost", porta, new Arbitro("Fim", 50, "Boxe", 20)), "continua a aceitar registos");

        // parar avisa os clientes, e dá para voltar a iniciar
        servidor.parar();
        igual(true, fim.await(3, TimeUnit.SECONDS), "os clientes sabem que o servidor parou");
        servidor.iniciar(porta);
        igual(true, Cliente.registar("localhost", porta, new Arbitro("Volta", 50, "Boxe", 20)), "voltou a iniciar");
        servidor.parar();
        a.close();
        b.close();
        System.out.println(feitos + " testes passaram");
    }
}
