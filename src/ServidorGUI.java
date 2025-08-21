import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ServidorGUI extends JFrame {

    private JTextArea logArea; // Área de log para eventos do servidor
    private JTextArea chatArea; // Área de chat para visualizar mensagens
    private JTextField mensagemField; // Campo de texto para digitar mensagens do servidor
    private JButton sendMessageButton; // Botão para enviar mensagens do servidor
    private JButton startButton, stopButton, viewJogadoresButton, viewClubesButton, viewCampeonatosButton, viewArbitrosButton;
    private ServerSocket serverSocket;
    private boolean servidorRodando = false;
    private List<Socket> clientesConectados; // Lista para manter os sockets dos clientes

    public ServidorGUI() {
        clientesConectados = new ArrayList<>(); // Inicializa a lista de clientes
        setTitle("Servidor de Gestão de Boxe");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Painel de log
        logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane logScrollPane = new JScrollPane(logArea);
        add(logScrollPane, BorderLayout.CENTER);

        // Painel de chat
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        add(chatScrollPane, BorderLayout.EAST);
        chatScrollPane.setPreferredSize(new Dimension(200, 0)); // Definir largura do chat

        // Painel para enviar mensagens do servidor
        JPanel sendPanel = new JPanel();
        mensagemField = new JTextField(15); // Campo de texto para digitar mensagens
        sendMessageButton = new JButton("Enviar Mensagem");
        sendPanel.add(mensagemField);
        sendPanel.add(sendMessageButton);
        add(sendPanel, BorderLayout.SOUTH);

        // Painel de botões
        JPanel buttonPanel = new JPanel();
        startButton = new JButton("Iniciar Servidor");
        stopButton = new JButton("Parar Servidor");
        stopButton.setEnabled(false);
        viewJogadoresButton = new JButton("Ver Jogadores");
        viewClubesButton = new JButton("Ver Clubes");
        viewCampeonatosButton = new JButton("Ver Campeonatos");
        viewArbitrosButton = new JButton("Ver Árbitros");

        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(viewJogadoresButton);
        buttonPanel.add(viewClubesButton);
        buttonPanel.add(viewCampeonatosButton);
        buttonPanel.add(viewArbitrosButton);
        add(buttonPanel, BorderLayout.NORTH);

        startButton.addActionListener(e -> iniciarServidor());
        stopButton.addActionListener(e -> pararServidor());
        viewJogadoresButton.addActionListener(e -> visualizarDados("jogadores.txt", "Jogadores"));
        viewClubesButton.addActionListener(e -> visualizarDados("clubes.txt", "Clubes"));
        viewCampeonatosButton.addActionListener(e -> visualizarDados("campeonatos.txt", "Campeonatos"));
        viewArbitrosButton.addActionListener(e -> visualizarDados("arbitros.txt", "Árbitros"));

        sendMessageButton.addActionListener(e -> enviarMensagemServidor()); // Envia mensagem do servidor

        setVisible(true);
    }

    private void iniciarServidor() {
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        servidorRodando = true;

        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(1234);
                log("Servidor iniciado na porta 1234...");

                while (servidorRodando) {
                    Socket socket = serverSocket.accept(); // Aceita a conexão do cliente
                    log("Cliente conectado: " + socket.getInetAddress());
                    clientesConectados.add(socket); // Adiciona o socket à lista de clientes

                    new Thread(() -> tratarCliente(socket)).start(); // Tratar cliente em nova thread
                }
            } catch (IOException e) {
                log("Erro no servidor: " + e.getMessage());
            }
        }).start();
    }

    // Método para tratar as mensagens de um cliente
    private void tratarCliente(Socket socket) {
        try {
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String ipCliente = socket.getInetAddress().getHostAddress(); // Obtém o endereço IP do cliente

            while (true) {
                try {
                    // Primeiro, tentamos receber um objeto
                    Object objetoRecebido = ois.readObject();

                    // Se for um objeto, processa-o
                    if (objetoRecebido instanceof Jogador) {
                        Jogador jogador = (Jogador) objetoRecebido;
                        log("Jogador recebido: " + jogador);
                        salvarDados("jogadores.txt", jogador.toString());
                    } else if (objetoRecebido instanceof Clube) {
                        Clube clube = (Clube) objetoRecebido;
                        log("Clube recebido: " + clube);
                        salvarDados("clubes.txt", clube.toString());
                    } else if (objetoRecebido instanceof Campeonato) {
                        Campeonato campeonato = (Campeonato) objetoRecebido;
                        log("Campeonato recebido: " + campeonato);
                        salvarDados("campeonatos.txt", campeonato.toString());
                    } else if (objetoRecebido instanceof Arbitro) {
                        Arbitro arbitro = (Arbitro) objetoRecebido;
                        log("Árbitro recebido: " + arbitro);
                        salvarDados("arbitros.txt", arbitro.toString());
                    }
                } catch (EOFException e) {
                    // Fim do stream
                    break;
                } catch (ClassNotFoundException e) {
                    log("Erro ao processar objeto: " + e.getMessage());
                }

                // Agora, tentamos ler uma mensagem do chat
                String mensagem = reader.readLine();
                if (mensagem != null) {
                    chatArea.append(ipCliente + ": " + mensagem + "\n"); // Adiciona a mensagem ao chat com o IP
                    enviarMensagemParaTodosOsClientes(ipCliente + ": " + mensagem, socket); // Envia a mensagem para todos os clientes, exceto para o remetente
                }
            }
        } catch (IOException e) {
            log("Erro ao receber dados: " + e.getMessage());
        } finally {
            try {
                clientesConectados.remove(socket); // Remove o socket da lista ao fechar
                socket.close();
            } catch (IOException e) {
                log("Erro ao fechar a conexão: " + e.getMessage());
            }
        }
    }

    // Método para enviar mensagem para todos os clientes, exceto para o remetente
    private void enviarMensagemParaTodosOsClientes(String mensagem, Socket remetente) {
        for (Socket cliente : clientesConectados) {
            if (!cliente.equals(remetente)) { // Verifica se não é o remetente
                try {
                    PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);
                    out.println(mensagem); // Envia mensagem para o cliente
                } catch (IOException e) {
                    log("Erro ao enviar mensagem para o cliente: " + e.getMessage());
                }
            }
        }
    }

    // Método para enviar mensagem do servidor
    private void enviarMensagemServidor() {
        String mensagem = mensagemField.getText().trim();
        if (!mensagem.isEmpty()) {
            chatArea.append("Servidor: " + mensagem + "\n"); // Adiciona a mensagem do servidor ao chat
            enviarMensagemParaTodosOsClientes("Servidor: " + mensagem, null); // Envia para todos os clientes
            mensagemField.setText(""); // Limpa o campo de texto
        }
    }

    private void pararServidor() {
        try {
            servidorRodando = false;
            for (Socket cliente : clientesConectados) {
                cliente.close(); // Fecha todas as conexões com os clientes
            }
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            log("Servidor parado.");
            startButton.setEnabled(true);
            stopButton.setEnabled(false);
        } catch (IOException e) {
            log("Erro ao parar o servidor: " + e.getMessage());
        }
    }

    private void visualizarDados(String nomeArquivo, String tipoDado) {
        try (BufferedReader br = new BufferedReader(new FileReader(nomeArquivo))) {
            StringBuilder sb = new StringBuilder();
            String linha;
            while ((linha = br.readLine()) != null) {
                sb.append(linha).append("\n");
            }
            JTextArea textArea = new JTextArea(sb.toString());
            JScrollPane scrollPane = new JScrollPane(textArea);
            textArea.setEditable(false);
            JOptionPane.showMessageDialog(null, scrollPane, "Dados de " + tipoDado, JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            log("Erro ao visualizar dados: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Erro ao carregar os dados de " + tipoDado, "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salvarDados(String nomeArquivo, String dados) {
        try (FileWriter fw = new FileWriter(nomeArquivo, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(dados);
            bw.newLine();
            log("Dados salvos em " + nomeArquivo);
        } catch (IOException e) {
            log("Erro ao salvar dados: " + e.getMessage());
        }
    }

    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ServidorGUI::new);
    }
}
