package com.example;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 5555;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private int[][] tabuleiro;
    private int tamanho = 19;
    private boolean vezPreto = true;
    private int capturasPreto = 0;
    private int capturasBranco = 0;
    private String historicoJogadas = "";

    public GameServer(int tamanho) {
        this.tamanho = tamanho;
        this.tabuleiro = new int[tamanho][tamanho];
    }

    public void iniciarServidor() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Servidor iniciado na porta " + PORT);
            System.out.println("Aguardando 2 jogadores...");

            // Aceitar 2 clientes
            ClientHandler cliente1 = new ClientHandler(this, serverSocket.accept(), 1);
            new Thread(cliente1).start();
            clients.add(cliente1);
            System.out.println("Jogador 1 (Preto) conectado!");

            ClientHandler cliente2 = new ClientHandler(this, serverSocket.accept(), 2);
            new Thread(cliente2).start();
            clients.add(cliente2);
            System.out.println("Jogador 2 (Branco) conectado!");

            // Notificar ambos os clientes que o jogo começou
            enviarMensagemATodos("JOGO_INICIADO:" + tamanho);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void processarJogada(int x, int y, int jogador) {
        // Validar se é a vez do jogador
        if ((jogador == 1 && !vezPreto) || (jogador == 2 && vezPreto)) {
            enviarParaCliente(jogador, "ERRO:Não é a sua vez!");
            return;
        }

        // Registar a jogada
        tabuleiro[x][y] = vezPreto ? 1 : 2;
        vezPreto = !vezPreto;
        
        String jogada = (jogador == 1 ? "●" : "○") + " " + ((char)('A' + x)) + (tamanho - y);
        historicoJogadas += jogada + "\n";

        // Enviar jogada para ambos os clientes
        enviarMensagemATodos("JOGADA:" + x + "," + y + "," + (jogador == 1 ? "1" : "2"));
        enviarMensagemATodos("HISTORICO:" + historicoJogadas);
        enviarMensagemATodos("VEZ:" + (vezPreto ? "1" : "2"));
    }

    public synchronized void enviarMensagemATodos(String mensagem) {
        for (ClientHandler cliente : clients) {
            cliente.enviarMensagem(mensagem);
        }
    }

    public synchronized void enviarParaCliente(int jogador, String mensagem) {
        if (jogador > 0 && jogador <= clients.size()) {
            clients.get(jogador - 1).enviarMensagem(mensagem);
        }
    }

    public static void main(String[] args) {
        GameServer servidor = new GameServer(19);
        servidor.iniciarServidor();
    }
}

class ClientHandler implements Runnable {
    private GameServer servidor;
    private Socket socket;
    private int jogador;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(GameServer servidor, Socket socket, int jogador) {
        this.servidor = servidor;
        this.socket = socket;
        this.jogador = jogador;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String mensagem;
            while ((mensagem = in.readLine()) != null) {
                if (mensagem.startsWith("JOGADA:")) {
                    String[] partes = mensagem.substring(7).split(",");
                    int x = Integer.parseInt(partes[0]);
                    int y = Integer.parseInt(partes[1]);
                    servidor.processarJogada(x, y, jogador);
                }
            }
        } catch (IOException e) {
            System.out.println("Jogador " + jogador + " desconectado!");
        }
    }

    public synchronized void enviarMensagem(String mensagem) {
        if (out != null) {
            out.println(mensagem);
        }
    }
}
