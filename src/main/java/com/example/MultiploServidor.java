package com.example;

import java.io.*;
import java.net.*;
import java.util.*;

public class MultiploServidor {
    static List<ClientHandler> ar = new ArrayList<>();
    static int i = 0;

    // ── Controlo do servidor embutido ────────────────────────────────────────
    private static ServerSocket serverSocket;
    private static Thread serverThread;
    private static boolean rodando = false;

    /** Inicia o servidor numa thread de fundo. Ignora se já estiver a correr. */
    public static void iniciar() {
        if (rodando) return;
        rodando = true;
        ar.clear();
        i = 0;

        serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(1234);
                System.out.println("Servidor iniciado na porta 1234.");
                while (rodando) {
                    try {
                        Socket s = serverSocket.accept();
                        System.out.println("Cliente " + i + " conectou: " + s);
                        DataInputStream dis = new DataInputStream(s.getInputStream());
                        DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                        ClientHandler mtch = new ClientHandler(s, "client" + i, dis, dos, i);
                        Thread t = new Thread(mtch);
                        ar.add(mtch);
                        t.start();
                        i++;
                    } catch (IOException e) {
                        if (!rodando) break; // Encerramento limpo
                    }
                }
            } catch (IOException e) {
                System.out.println("Erro ao iniciar servidor: " + e.getMessage());
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    /** Para o servidor e fecha todas as ligações. */
    public static void parar() {
        rodando = false;
        try {
            for (ClientHandler c : new ArrayList<>(ar)) {
                try { c.s.close(); } catch (IOException ignored) {}
            }
            ar.clear();
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Erro ao parar servidor: " + e.getMessage());
        }
        System.out.println("Servidor parado.");
    }

    /** Para e reinicia o servidor do zero. */
    public static void reiniciar() {
        parar();
        // Pequena pausa para garantir que a porta fica livre
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
        iniciar();
    }

    // Mantém o main() original para quem quiser correr o servidor standalone
    public static void main(String[] args) throws IOException {
        iniciar();
        // Mantém a JVM viva
        try { Thread.currentThread().join(); } catch (InterruptedException ignored) {}
    }

    static class ClientHandler implements Runnable {
        final DataInputStream dis;
        final DataOutputStream dos;
        final Socket s;
        private String name;
        boolean isLoggedin;

        ClientHandler(Socket s, String string, DataInputStream dis, DataOutputStream dos, int id) {
            this.s = s;
            this.dis = dis;
            this.dos = dos;
            this.name = string;
            this.isLoggedin = true;
            try {
                dos.writeUTF("ID:" + id);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {
            try {
                dos.writeUTF("Conetado (" + this.name + ")");
            } catch (IOException e) {}
            String recebido;
            while (true) {
                try {
                    recebido = dis.readUTF();
                    System.out.println(this.name + " enviou: " + recebido);
                    if (recebido.equals("logout")) {
                        this.isLoggedin = false;
                        this.s.close();
                        ar.remove(this);
                        for (ClientHandler mc : ar)
                            mc.dos.writeUTF(this.name + " desconectou.");
                        break;
                    }
                    for (ClientHandler mc : ar) {
                        if (!mc.name.equals(this.name))
                            mc.dos.writeUTF(recebido);
                    }
                } catch (IOException e) {
                    break;
                }
            }
            try { this.dis.close(); this.dos.close(); } catch (IOException e) {}
        }
    }
}
