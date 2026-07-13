package com.example;

import java.io.*;
import java.net.*;
import javafx.application.Platform;

public class MultiploCliente {
    final static int ServerPort = 1234;
    
    private static DataOutputStream dos;
    private static DataInputStream dis;
    private static Socket s;
    private static TabuleiroController tabuleiroCtrl;
    private static int jogadorID = -1; // -1 = não definido, 0 = Pretas, 1 = Brancas

    public static int getJogadorID() {
        return jogadorID;
    }

    public static void iniciarConexao(String ip, TabuleiroController controller) {
        tabuleiroCtrl = controller;

        Thread readMessage = new Thread(new Runnable(){
            @Override
            public void run() {
                try {
                    InetAddress ipAddr = InetAddress.getByName(ip);
                    s = new Socket(ipAddr, ServerPort);
                    dis = new DataInputStream(s.getInputStream());
                    dos = new DataOutputStream(s.getOutputStream());

                    while(true){
                        try {                        
                            String recebido = dis.readUTF();
                            System.out.println("Recebido do servidor: " + recebido);
                            
                            // Define se este cliente controla as Pretas (0) ou Brancas (1)
                            if (recebido.startsWith("ID:")) {
                                jogadorID = Integer.parseInt(recebido.substring(3).trim());
                                Platform.runLater(() -> {
                                    if (tabuleiroCtrl != null) {
                                        tabuleiroCtrl.atualizarTextoTurnoEBloqueio();
                                    }
                                });
                            }
                            // Recebe a jogada remota do oponente
                            else if (recebido.contains(",")) {
                                String[] partes = recebido.split(",");
                                int x = Integer.parseInt(partes[0].trim());
                                int y = Integer.parseInt(partes[1].trim());

                                Platform.runLater(() -> {
                                    if (tabuleiroCtrl != null) {
                                        tabuleiroCtrl.receberJogadaRemota(x, y);
                                    }
                                });
                            }
                            // Recebe o sinal de que o oponente passou a vez
                            else if (recebido.equals("PASSAR")) {
                                Platform.runLater(() -> {
                                    if (tabuleiroCtrl != null) {
                                        tabuleiroCtrl.receberPassarVezRemoto();
                                    }
                                });
                            }
                        } catch (Exception e) {
                            System.out.println("Conexão perdida.");
                            break;
                        }
                    }
                } catch(Exception e) {
                    e.printStackTrace();
                }
            }
        });
        
        readMessage.setDaemon(true); 
        readMessage.start(); 
    }

    public static void enviarMovimento(int x, int y) {
        try {
            if (dos != null) {
                dos.writeUTF(x + "," + y); 
                dos.flush();
            }
        } catch (IOException e) {
            System.out.println("Erro ao enviar jogada.");
        }
    }

    public static void enviarPassarVez() {
        try {
            if (dos != null) {
                dos.writeUTF("PASSAR");
                dos.flush();
            }
        } catch (IOException e) {
            System.out.println("Erro ao enviar passar vez.");
        }
    }
}