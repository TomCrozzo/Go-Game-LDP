package com.example;

import java.io.*;
import java.net.*;

public class GameClient {
    private String serverAddress;
    private int serverPort;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private TabuleiroController controller;
    private boolean conectado = false;

    public GameClient(String serverAddress, int serverPort, TabuleiroController controller) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        this.controller = controller;
    }

    public boolean conectarAoServidor() {
        try {
            socket = new Socket(serverAddress, serverPort);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            conectado = true;
            System.out.println("Conectado ao servidor em " + serverAddress + ":" + serverPort);

            // Iniciar thread para receber mensagens do servidor
            new Thread(this::ouvirServidor).start();
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao conectar ao servidor: " + e.getMessage());
            return false;
        }
    }

    private void ouvirServidor() {
        try {
            String mensagem;
            while ((mensagem = in.readLine()) != null && conectado) {
                processarMensagem(mensagem);
            }
        } catch (IOException e) {
            System.err.println("Desconectado do servidor!");
            conectado = false;
        }
    }

    private void processarMensagem(String mensagem) {
        if (mensagem.startsWith("JOGO_INICIADO:")) {
            int tamanho = Integer.parseInt(mensagem.substring(14));
            System.out.println("Jogo iniciado! Tamanho: " + tamanho + "x" + tamanho);
        } else if (mensagem.startsWith("JOGADA:")) {
            String[] partes = mensagem.substring(7).split(",");
            int x = Integer.parseInt(partes[0]);
            int y = Integer.parseInt(partes[1]);
            int jogador = Integer.parseInt(partes[2]);
            controller.receberJogadaRemota(x, y, jogador);
        } else if (mensagem.startsWith("HISTORICO:")) {
            String historico = mensagem.substring(10);
            controller.atualizarHistoricoRemoto(historico);
        } else if (mensagem.startsWith("VEZ:")) {
            int jogador = Integer.parseInt(mensagem.substring(4));
            controller.atualizarVezRemota(jogador);
        } else if (mensagem.startsWith("ERRO:")) {
            System.err.println(mensagem.substring(5));
        }
    }

    public void enviarJogada(int x, int y) {
        if (conectado && out != null) {
            out.println("JOGADA:" + x + "," + y);
        }
    }

    public boolean estaConectado() {
        return conectado;
    }

    public void desconectar() {
        try {
            conectado = false;
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
