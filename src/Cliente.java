import java.io.Closeable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.function.Consumer;

/** A ligação ao servidor, sem janela. */
public final class Cliente {
    private Cliente() {
    }

    /** Envia um registo e devolve true só quando o servidor confirma que o guardou. */
    public static boolean registar(String servidor, int porta, Serializable registo) throws IOException {
        try (Socket socket = ligar(servidor, porta)) {
            socket.setSoTimeout(5000);
            ObjectOutputStream saida = new ObjectOutputStream(socket.getOutputStream());
            saida.writeObject(registo);
            saida.flush();
            return Boolean.TRUE.equals(new ObjectInputStream(socket.getInputStream()).readObject());
        } catch (ClassNotFoundException e) {
            throw new IOException("Resposta inesperada do servidor", e);
        }
    }

    private static Socket ligar(String servidor, int porta) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(servidor, porta), 3000);
        return socket;
    }

    /** Uma ligação de chat, aberta enquanto a janela estiver aberta. */
    public static class Chat implements Closeable {
        private final Socket socket;
        private final ObjectOutputStream saida;

        public Chat(String servidor, int porta, Consumer<String> aoReceber, Runnable aoTerminar) throws IOException {
            socket = ligar(servidor, porta);
            saida = new ObjectOutputStream(socket.getOutputStream());
            enviar(Protocolo.ENTRAR_NO_CHAT);
            Thread escuta = new Thread(() -> {
                try {
                    ObjectInputStream entrada = new ObjectInputStream(socket.getInputStream());
                    entrada.setObjectInputFilter(Protocolo.FILTRO);
                    while (true) aoReceber.accept((String) entrada.readObject());
                } catch (IOException | ClassNotFoundException e) {
                    aoTerminar.run();
                }
            });
            escuta.setDaemon(true);
            escuta.start();
        }

        public final synchronized void enviar(String mensagem) throws IOException {
            saida.writeObject(mensagem);
            saida.flush();
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}
