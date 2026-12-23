import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class ServidorGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextArea logArea = area("Registo do servidor");
    private final JTextArea chatArea = area("Chat");
    private final JTextField mensagemField = new JTextField();
    private final JButton startButton = new JButton("Iniciar Servidor");
    private final JButton stopButton = new JButton("Parar Servidor");
    private final JButton sendButton = new JButton("Enviar Mensagem");
    private final transient Servidor servidor;

    public ServidorGUI() {
        super("Servidor de Gestão de Boxe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        servidor = new Servidor(Path.of(""), m -> escrever(logArea, m), m -> escrever(chatArea, m));

        JPanel botoes = new JPanel();
        botoes.add(startButton);
        botoes.add(stopButton);
        botoes.add(verBotao("Ver Jogadores", "jogadores.txt", "Jogadores"));
        botoes.add(verBotao("Ver Clubes", "clubes.txt", "Clubes"));
        botoes.add(verBotao("Ver Campeonatos", "campeonatos.txt", "Campeonatos"));
        botoes.add(verBotao("Ver Árbitros", "arbitros.txt", "Árbitros"));

        JPanel enviar = new JPanel(new BorderLayout(8, 8));
        enviar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        enviar.add(mensagemField, BorderLayout.CENTER);
        enviar.add(sendButton, BorderLayout.EAST);

        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setPreferredSize(new Dimension(280, 0));
        add(botoes, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(chatScroll, BorderLayout.EAST);
        add(enviar, BorderLayout.SOUTH);

        startButton.addActionListener(e -> iniciarServidor());
        stopButton.addActionListener(e -> {
            servidor.parar();
            ligado(false);
        });
        sendButton.addActionListener(e -> enviarMensagem());
        mensagemField.addActionListener(e -> enviarMensagem());

        ligado(false);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void iniciarServidor() {
        try {
            servidor.iniciar(Protocolo.PORTA);
            ligado(true);
        } catch (IOException e) {
            escrever(logArea, "Não foi possível abrir a porta " + Protocolo.PORTA + ": " + e.getMessage());
        }
    }

    private void ligado(boolean sim) {
        startButton.setEnabled(!sim);
        stopButton.setEnabled(sim);
        sendButton.setEnabled(sim);
        mensagemField.setEnabled(sim);
    }

    private void enviarMensagem() {
        String mensagem = mensagemField.getText().trim();
        if (mensagem.isEmpty()) return;
        escrever(chatArea, "Servidor: " + mensagem);
        servidor.enviarDoServidor(mensagem);
        mensagemField.setText("");
    }

    private JButton verBotao(String texto, String ficheiro, String tipo) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> {
            try {
                Path caminho = Path.of(ficheiro);
                String dados = Files.exists(caminho) ? Files.readString(caminho) : "Ainda não há registos.";
                JTextArea texto2 = new JTextArea(dados, 15, 60);
                texto2.setEditable(false);
                JOptionPane.showMessageDialog(this, new JScrollPane(texto2), "Dados de " + tipo, JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar os dados de " + tipo + ": " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
        return b;
    }

    private static JTextArea area(String titulo) {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setBorder(BorderFactory.createTitledBorder(titulo));
        return a;
    }

    /** O servidor chama isto de outras threads, e o Swing só pode ser alterado na dele. */
    private static void escrever(JTextArea area, String linha) {
        SwingUtilities.invokeLater(() -> {
            area.append(linha + "\n");
            area.setCaretPosition(area.getDocument().getLength());
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ServidorGUI::new);
    }
}
