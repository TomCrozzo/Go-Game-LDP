package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;

public class ConexaoController {

    @FXML private TextField txtServidorIP;
    @FXML private TextField txtServidorPorta;
    @FXML private Label lblStatus;
    @FXML private Button btnConectar;
    @FXML private Button btnServidor;

    @FXML
    public void initialize() {
        txtServidorIP.setText("localhost");
        txtServidorPorta.setText("5555");
        lblStatus.setText("Pronto para conectar");
    }

    @FXML
    void conectarComoCliente(ActionEvent event) {
        String ip = txtServidorIP.getText();
        int porta;

        try {
            porta = Integer.parseInt(txtServidorPorta.getText());
        } catch (NumberFormatException e) {
            lblStatus.setText("Porta inválida!");
            return;
        }

        lblStatus.setText("Conectando a " + ip + ":" + porta + "...");
        btnConectar.setDisable(true);

        // Conectar em thread separada para não bloquear UI
        new Thread(() -> {
            GameClient cliente = new GameClient(ip, porta, null);
            if (cliente.conectarAoServidor()) {
                lblStatus.setText("Conectado com sucesso!");
                // Guardar cliente para uso posterior
                App.setClienteJogo(cliente);
                try {
                    Thread.sleep(1000);
                    javafx.application.Platform.runLater(() -> {
                        try {
                            App.setRoot("tabuleiro");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } else {
                lblStatus.setText("Falha na conexão!");
                btnConectar.setDisable(false);
            }
        }).start();
    }

    @FXML
    void iniciarServidor(ActionEvent event) {
        lblStatus.setText("Iniciando servidor...");
        btnServidor.setDisable(true);

        // Iniciar servidor em thread separada
        new Thread(() -> {
            int tamanho = 19; // Ou ler de configurações
            GameServer servidor = new GameServer(tamanho);
            servidor.iniciarServidor();
        }).start();

        lblStatus.setText("Servidor iniciado! Aguardando jogadores...");
    }

    @FXML
    void voltarMenu(ActionEvent event) {
        try {
            App.setRoot("janela");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
