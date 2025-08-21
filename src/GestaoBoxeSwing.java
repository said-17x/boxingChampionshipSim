import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.net.Socket;

public class GestaoBoxeSwing {

    private static JTextArea chatArea;
    private static PrintWriter out;

    public static void main(String[] args) {
        JFrame frame = new JFrame("Sistema de Gestão de Campeonatos de Boxe");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);

        // Cria o JTabbedPane para as abas de cadastros
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Cadastrar Jogador", criarPainelJogador());
        tabbedPane.addTab("Cadastrar Clube", criarPainelClube());
        tabbedPane.addTab("Cadastrar Campeonato", criarPainelCampeonato());
        tabbedPane.addTab("Cadastrar Árbitro", criarPainelArbitro());

        // Painel de Chat
        JPanel chatPanel = criarPainelChat();
        tabbedPane.addTab("Chat", chatPanel);

        frame.add(tabbedPane);
        frame.setVisible(true);

        // Conecta ao servidor para troca de mensagens
        conectarServidor();
    }

    // Método para criar o painel de chat
    public static JPanel criarPainelChat() {
        JPanel panel = new JPanel(new BorderLayout());

        chatArea = new JTextArea(10, 30);
        chatArea.setEditable(false);
        JScrollPane chatScroll = new JScrollPane(chatArea);

        JTextField messageField = new JTextField();
        JButton sendButton = new JButton("Enviar");

        panel.add(chatScroll, BorderLayout.CENTER);
        panel.add(messageField, BorderLayout.SOUTH);
        panel.add(sendButton, BorderLayout.EAST);

        // Ação do botão enviar
        sendButton.addActionListener((ActionEvent e) -> {
            String message = messageField.getText();
            if (!message.isEmpty()) {
                out.println(message);  // Envia mensagem ao servidor
                chatArea.append("Você: " + message + "\n");
                messageField.setText("");  // Limpa o campo
            }
        });

        return panel;
    }

    // Método para conectar ao servidor de chat
    private static void conectarServidor() {
        try {
            Socket socket = new Socket("localhost", 1234);
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Thread para escutar mensagens do servidor
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        chatArea.append("Servidor: " + msg + "\n");
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor", "Erro", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Método para criar o painel de cadastro de jogador
    public static JPanel criarPainelJogador() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));

        JLabel nameLabel = new JLabel("Nome do Jogador:");
        JTextField nameField = new JTextField();
        JLabel ageLabel = new JLabel("Idade:");
        JTextField ageField = new JTextField();
        JLabel categoryLabel = new JLabel("Categoria (Senior/Junior/Infantil):");
        JTextField categoryField = new JTextField();
        JLabel yearsLabel = new JLabel("Anos no Clube:");
        JTextField yearsField = new JTextField();
        JLabel nationalGamesLabel = new JLabel("Número de Jogos Nacionais:");
        JTextField nationalGamesField = new JTextField();
        JLabel internationalGamesLabel = new JLabel("Número de Jogos Internacionais:");
        JTextField internationalGamesField = new JTextField();
        JLabel winsLabel = new JLabel("Número de Vitórias:");
        JTextField winsField = new JTextField();
        JButton submitButton = new JButton("Cadastrar Jogador");

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Envia os dados de Jogador para o servidor
                enviarDadosJogador(nameField.getText(), ageField.getText(), categoryField.getText(),
                        yearsField.getText(), nationalGamesField.getText(), internationalGamesField.getText(), winsField.getText());
            }
        });

        // Adiciona componentes ao painel
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(ageLabel);
        panel.add(ageField);
        panel.add(categoryLabel);
        panel.add(categoryField);
        panel.add(yearsLabel);
        panel.add(yearsField);
        panel.add(nationalGamesLabel);
        panel.add(nationalGamesField);
        panel.add(internationalGamesLabel);
        panel.add(internationalGamesField);
        panel.add(winsLabel);
        panel.add(winsField);
        panel.add(submitButton);

        return panel;
    }

    // Método para criar o painel de cadastro de clube
    public static JPanel criarPainelClube() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        JLabel nameLabel = new JLabel("Nome do Clube:");
        JTextField nameField = new JTextField();
        JLabel locationLabel = new JLabel("Localização:");
        JTextField locationField = new JTextField();
        JLabel presidentLabel = new JLabel("Nome do Presidente:");
        JTextField presidentField = new JTextField();
        JLabel coachLabel = new JLabel("Nome do Treinador:");
        JTextField coachField = new JTextField();
        JButton submitButton = new JButton("Cadastrar Clube");

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Envia os dados de Clube para o servidor
                enviarDadosClube(nameField.getText(), locationField.getText(), presidentField.getText(), coachField.getText());
            }
        });

        // Adiciona componentes ao painel
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(locationLabel);
        panel.add(locationField);
        panel.add(presidentLabel);
        panel.add(presidentField);
        panel.add(coachLabel);
        panel.add(coachField);
        panel.add(submitButton);

        return panel;
    }

    // Método para criar o painel de cadastro de campeonato
    public static JPanel criarPainelCampeonato() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        JLabel titleLabel = new JLabel("Título do Campeonato:");
        JTextField titleField = new JTextField();
        JLabel locationLabel = new JLabel("Local:");
        JTextField locationField = new JTextField();
        JLabel periodLabel = new JLabel("Período:");
        JTextField periodField = new JTextField();
        JLabel teamsLabel = new JLabel("Número de Equipas:");
        JTextField teamsField = new JTextField();
        JButton submitButton = new JButton("Cadastrar Campeonato");

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Envia os dados de Campeonato para o servidor
                enviarDadosCampeonato(titleField.getText(), locationField.getText(), periodField.getText(), teamsField.getText());
            }
        });

        // Adiciona componentes ao painel
        panel.add(titleLabel);
        panel.add(titleField);
        panel.add(locationLabel);
        panel.add(locationField);
        panel.add(periodLabel);
        panel.add(periodField);
        panel.add(teamsLabel);
        panel.add(teamsField);
        panel.add(submitButton);

        return panel;
    }

    // Método para criar o painel de cadastro de árbitro
    public static JPanel criarPainelArbitro() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        JLabel nameLabel = new JLabel("Nome do Árbitro:");
        JTextField nameField = new JTextField();
        JLabel ageLabel = new JLabel("Idade:");
        JTextField ageField = new JTextField();
        JLabel experienceLabel = new JLabel("Anos de Experiência:");
        JTextField experienceField = new JTextField();
        JButton submitButton = new JButton("Cadastrar Árbitro");

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Envia os dados de Árbitro para o servidor
                enviarDadosArbitro(nameField.getText(), ageField.getText(), experienceField.getText());
            }
        });

        // Adiciona componentes ao painel
        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(ageLabel);
        panel.add(ageField);
        panel.add(experienceLabel);
        panel.add(experienceField);
        panel.add(submitButton);

        return panel;
    }

   // Método para enviar dados de Jogador ao servidor
    public static void enviarDadosJogador(String nome, String idade, String categoria, String anosNoClube,
                                          String jogosNacionais, String jogosInternacionais, String vitorias) {
        try {
            Socket socket = new Socket("localhost", 1234); // Ajuste o IP se necessário
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            Jogador jogador = new Jogador(nome, Integer.parseInt(idade), "Boxe", categoria,
                    Integer.parseInt(anosNoClube), Integer.parseInt(jogosNacionais),
                    Integer.parseInt(jogosInternacionais), Integer.parseInt(vitorias));

            oos.writeObject(jogador);
            oos.close();
            socket.close();

            JOptionPane.showMessageDialog(null, "Jogador cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para enviar dados de Clube ao servidor
    public static void enviarDadosClube(String nome, String localizacao, String presidente, String treinador) {
        try {
            Socket socket = new Socket("localhost", 1234);
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            Clube clube = new Clube(nome, localizacao, presidente, treinador);
            oos.writeObject(clube);
            oos.close();
            socket.close();

            JOptionPane.showMessageDialog(null, "Clube cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
			JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para enviar dados de Campeonato ao servidor
    public static void enviarDadosCampeonato(String titulo, String local, String periodo, String numeroEquipas) {
        try {
            Socket socket = new Socket("localhost", 1234);
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            Campeonato campeonato = new Campeonato(titulo, "Boxe", local, periodo, Integer.parseInt(numeroEquipas));
            oos.writeObject(campeonato);
            oos.close();
            socket.close();

            JOptionPane.showMessageDialog(null, "Campeonato cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método para enviar dados de Árbitro ao servidor
    public static void enviarDadosArbitro(String nome, String idade, String anosExperiencia) {
        try {
            Socket socket = new Socket("localhost", 1234);
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            Arbitro arbitro = new Arbitro(nome, Integer.parseInt(idade), "Boxe", Integer.parseInt(anosExperiencia));
            oos.writeObject(arbitro);
            oos.close();
            socket.close();

            JOptionPane.showMessageDialog(null, "Árbitro cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Erro ao conectar ao servidor.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
