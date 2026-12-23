import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** O servidor sem janela: recebe registos, guarda-os em ficheiros e distribui as mensagens do chat. */
public class Servidor {
    private final Path pasta;
    private final Consumer<String> log;
    private final Consumer<String> chat;
    private final Set<Socket> ligacoes = ConcurrentHashMap.newKeySet();
    private final Map<Socket, ObjectOutputStream> noChat = new ConcurrentHashMap<>();
    private volatile ServerSocket serverSocket;

    public Servidor(Path pasta, Consumer<String> log, Consumer<String> chat) {
        this.pasta = pasta;
        this.log = log;
        this.chat = chat;
    }

    /** Abre a porta (lança IOException se já estiver ocupada) e atende os clientes noutra thread. */
    public void iniciar(int porta) throws IOException {
        ServerSocket aberto = new ServerSocket(porta);
        serverSocket = aberto;
        log.accept("Servidor iniciado na porta " + aberto.getLocalPort() + "...");
        emSegundoPlano(() -> {
            while (!aberto.isClosed()) {
                try {
                    Socket socket = aberto.accept();
                    ligacoes.add(socket);
                    emSegundoPlano(() -> tratarCliente(socket));
                } catch (IOException e) {
                    if (!aberto.isClosed()) log.accept("Erro no servidor: " + e.getMessage());
                }
            }
        });
    }

    public int porta() {
        return serverSocket.getLocalPort();
    }

    public void parar() {
        fechar(serverSocket);
        ligacoes.forEach(Servidor::fechar);
        log.accept("Servidor parado.");
    }

    private void tratarCliente(Socket socket) {
        String ip = socket.getInetAddress().getHostAddress();
        try {
            ObjectOutputStream saida = new ObjectOutputStream(socket.getOutputStream());
            saida.flush();
            ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
            entrada.setObjectInputFilter(Protocolo.FILTRO);
            while (true) {
                Object recebido = entrada.readObject();
                if (Protocolo.ENTRAR_NO_CHAT.equals(recebido)) {
                    noChat.put(socket, saida);
                    log.accept("Cliente no chat: " + ip);
                } else if (recebido instanceof String mensagem) {
                    chat.accept(ip + ": " + mensagem);
                    enviarParaTodos(ip + ": " + mensagem, socket);
                } else {
                    // Só responde "true" depois de o registo estar mesmo guardado
                    enviar(saida, guardar(recebido));
                }
            }
        } catch (EOFException e) {
            // o cliente fechou a ligação
        } catch (IOException | ClassNotFoundException e) {
            if (!serverSocket.isClosed() && !socket.isClosed()) log.accept("Ligação de " + ip + " terminada: " + e.getMessage());
        } finally {
            noChat.remove(socket);
            ligacoes.remove(socket);
            fechar(socket);
        }
    }

    public void enviarDoServidor(String mensagem) {
        enviarParaTodos("Servidor: " + mensagem, null);
    }

    private void enviarParaTodos(String mensagem, Socket remetente) {
        noChat.forEach((socket, saida) -> {
            if (socket == remetente) return;
            try {
                enviar(saida, mensagem);
            } catch (IOException e) {
                fechar(socket); // a thread desse cliente trata do resto
            }
        });
    }

    private static void enviar(ObjectOutputStream saida, Serializable objeto) throws IOException {
        synchronized (saida) {
            saida.writeObject(objeto);
            saida.flush();
        }
    }

    private boolean guardar(Object registo) {
        String ficheiro = registo instanceof Jogador ? "jogadores.txt"
                : registo instanceof Clube ? "clubes.txt"
                : registo instanceof Campeonato ? "campeonatos.txt"
                : registo instanceof Arbitro ? "arbitros.txt" : null;
        if (ficheiro == null) return false;
        try {
            synchronized (this) {
                Files.write(pasta.resolve(ficheiro), List.of(registo.toString()), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
            log.accept("Guardado em " + ficheiro + ": " + registo);
            return true;
        } catch (IOException e) {
            log.accept("Erro ao guardar em " + ficheiro + ": " + e.getMessage());
            return false;
        }
    }

    private static void emSegundoPlano(Runnable tarefa) {
        Thread t = new Thread(tarefa);
        t.setDaemon(true);
        t.start();
    }

    private static void fechar(java.io.Closeable recurso) {
        try {
            if (recurso != null) recurso.close();
        } catch (IOException e) {
            // já não há nada a fazer com esta ligação
        }
    }
}
