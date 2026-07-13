package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

public class ConectarController {

    @FXML private TextField campoServidor;
    @FXML private Button btnConectar;
    @FXML private Button btnVoltar;

    // Definido pelo HomeScreenController antes de mostrar esta tela:
    // true  = vem de "Nova Partida" (limpa o tabuleiro depois de ligar)
    // false = vem de "Continuar Jogo" (mantém o tabuleiro guardado)
    public static boolean novaPartida = false;

    @FXML
    public void initialize() {
        ConfiguracoesAudio config = ConfiguracoesAudio.carregar();
        campoServidor.setText(config.servidorIP != null ? config.servidorIP : "localhost");
        campoServidor.requestFocus();
        campoServidor.selectAll();
    }

    @FXML
    void handleConectar(ActionEvent event) {
        String ip = campoServidor.getText();
        ConfiguracoesAudio.guardarServidorIP(ip);

        if (novaPartida) {
            ConfiguracoesAudio.limparPartida();
        }

        try {
            App.setRoot("tabuleiro");
        } catch (Exception e) {
            e.printStackTrace();
        }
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
