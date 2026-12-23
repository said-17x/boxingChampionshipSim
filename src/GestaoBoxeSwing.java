import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.io.Serializable;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class GestaoBoxeSwing extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String MODALIDADE = "Boxe";

    private final JTextArea chatArea = new JTextArea();
    private final JTextField mensagemField = new JTextField();
    private final JButton chatButton = new JButton("Ligar ao chat");
    private transient Cliente.Chat chat;

    /** Cria o registo a partir dos campos. Lança IllegalArgumentException se faltar ou estiver errado algum valor. */
    interface Formulario {
        Serializable ler();
    }

    public GestaoBoxeSwing() {
        super("Sistema de Gestão de Campeonatos de Boxe");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Jogador", painelJogador());
        abas.addTab("Clube", painelClube());
        abas.addTab("Campeonato", painelCampeonato());
        abas.addTab("Árbitro", painelArbitro());
        abas.addTab("Chat", painelChat());
        add(abas);
        setSize(640, 480);
        setLocationRelativeTo(null);
    }

    /* ---------- registos ---------- */

    private JPanel painelJogador() {
        JTextField nome = new JTextField(), idade = new JTextField(), anos = new JTextField();
        JTextField nacionais = new JTextField(), internacionais = new JTextField(), vitorias = new JTextField();
        JComboBox<String> categoria = new JComboBox<>(new String[] {"Senior", "Junior", "Infantil"});
        return painel("Cadastrar Jogador", "Jogador cadastrado com sucesso!", () -> {
            int jogosNacionais = numero(nacionais, "Número de Jogos Nacionais");
            int jogosInternacionais = numero(internacionais, "Número de Jogos Internacionais");
            int numeroVitorias = numero(vitorias, "Número de Vitórias");
            if (numeroVitorias > jogosNacionais + jogosInternacionais) {
                throw new IllegalArgumentException("O jogador não pode ter mais vitórias do que jogos.");
            }
            return new Jogador(texto(nome, "Nome do Jogador"), numero(idade, "Idade"), MODALIDADE, (String) categoria.getSelectedItem(),
                    numero(anos, "Anos no Clube"), jogosNacionais, jogosInternacionais, numeroVitorias);
        }, "Nome do Jogador:", nome, "Idade:", idade, "Categoria:", categoria, "Anos no Clube:", anos,
                "Número de Jogos Nacionais:", nacionais, "Número de Jogos Internacionais:", internacionais, "Número de Vitórias:", vitorias);
    }

    private JPanel painelClube() {
        JTextField nome = new JTextField(), local = new JTextField(), presidente = new JTextField(), treinador = new JTextField();
        return painel("Cadastrar Clube", "Clube cadastrado com sucesso!",
                () -> new Clube(texto(nome, "Nome do Clube"), texto(local, "Localização"), texto(presidente, "Nome do Presidente"), texto(treinador, "Nome do Treinador")),
                "Nome do Clube:", nome, "Localização:", local, "Nome do Presidente:", presidente, "Nome do Treinador:", treinador);
    }

    private JPanel painelCampeonato() {
        JTextField titulo = new JTextField(), local = new JTextField(), periodo = new JTextField(), equipas = new JTextField();
        return painel("Cadastrar Campeonato", "Campeonato cadastrado com sucesso!",
                () -> new Campeonato(texto(titulo, "Título do Campeonato"), MODALIDADE, texto(local, "Local"), texto(periodo, "Período"), numero(equipas, "Número de Equipas")),
                "Título do Campeonato:", titulo, "Local:", local, "Período:", periodo, "Número de Equipas:", equipas);
    }

    private JPanel painelArbitro() {
        JTextField nome = new JTextField(), idade = new JTextField(), experiencia = new JTextField();
        return painel("Cadastrar Árbitro", "Árbitro cadastrado com sucesso!",
                () -> new Arbitro(texto(nome, "Nome do Árbitro"), numero(idade, "Idade"), MODALIDADE, numero(experiencia, "Anos de Experiência")),
                "Nome do Árbitro:", nome, "Idade:", idade, "Anos de Experiência:", experiencia);
    }

    private JPanel painel(String textoBotao, String sucesso, Formulario formulario, Object... etiquetasECampos) {
        JPanel campos = new JPanel(new GridLayout(0, 2, 10, 10));
        for (int i = 0; i < etiquetasECampos.length; i += 2) {
            campos.add(new JLabel((String) etiquetasECampos[i]));
            campos.add((JComponent) etiquetasECampos[i + 1]);
        }
        JButton botao = new JButton(textoBotao);
        botao.addActionListener(e -> {
            Serializable registo;
            try {
                registo = formulario.ler();
            } catch (IllegalArgumentException ex) {
                aviso(ex.getMessage());
                return;
            }
            try {
                if (!Cliente.registar(Protocolo.SERVIDOR, Protocolo.PORTA, registo)) {
                    aviso("O servidor recebeu os dados mas não os conseguiu guardar.");
                    return;
                }
                JOptionPane.showMessageDialog(this, sucesso, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                for (int i = 1; i < etiquetasECampos.length; i += 2) {
                    if (etiquetasECampos[i] instanceof JTextField campo) campo.setText("");
                }
            } catch (IOException ex) {
                aviso("Não foi possível ligar ao servidor. Inicie-o primeiro e tente de novo.");
            }
        });
        JPanel topo = new JPanel(new BorderLayout(10, 16));
        topo.add(campos, BorderLayout.NORTH);
        topo.add(botao, BorderLayout.SOUTH);
        JPanel tudo = new JPanel(new BorderLayout());
        tudo.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        tudo.add(topo, BorderLayout.NORTH);
        return tudo;
    }

    private static String texto(JTextField campo, String nome) {
        String t = campo.getText().trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Preencha o campo \"" + nome + "\".");
        return t;
    }

    private static int numero(JTextField campo, String nome) {
        String t = texto(campo, nome);
        if (!t.matches("\\d{1,6}")) throw new IllegalArgumentException("O campo \"" + nome + "\" deve ser um número inteiro, sem sinal.");
        return Integer.parseInt(t);
    }

    private void aviso(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    /* ---------- chat ---------- */

    private JPanel painelChat() {
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatButton.addActionListener(e -> botaoChat());
        mensagemField.addActionListener(e -> botaoChat());
        JPanel baixo = new JPanel(new BorderLayout(8, 8));
        baixo.add(mensagemField, BorderLayout.CENTER);
        baixo.add(chatButton, BorderLayout.EAST);
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        panel.add(new JScrollPane(chatArea), BorderLayout.CENTER);
        panel.add(baixo, BorderLayout.SOUTH);
        return panel;
    }

    /** O mesmo botão liga ao chat e, depois de ligado, envia a mensagem. */
    private void botaoChat() {
        if (chat == null) {
            ligarChat(true);
            return;
        }
        String mensagem = mensagemField.getText().trim();
        if (mensagem.isEmpty()) return;
        try {
            chat.enviar(mensagem);
            chatArea.append("Você: " + mensagem + "\n");
            mensagemField.setText("");
        } catch (IOException e) {
            chatDesligado();
        }
    }

    private void ligarChat(boolean avisar) {
        try {
            chat = new Cliente.Chat(Protocolo.SERVIDOR, Protocolo.PORTA,
                    m -> SwingUtilities.invokeLater(() -> chatArea.append(m + "\n")),
                    () -> SwingUtilities.invokeLater(this::chatDesligado));
            chatArea.append("Ligado ao chat.\n");
            chatButton.setText("Enviar");
        } catch (IOException e) {
            if (avisar) aviso("Não foi possível ligar ao servidor. Inicie-o primeiro e tente de novo.");
        }
    }

    private void chatDesligado() {
        if (chat == null) return;
        chat = null;
        chatArea.append("A ligação ao servidor terminou.\n");
        chatButton.setText("Ligar ao chat");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestaoBoxeSwing janela = new GestaoBoxeSwing();
            janela.setVisible(true);
            janela.ligarChat(false);
        });
    }
}
