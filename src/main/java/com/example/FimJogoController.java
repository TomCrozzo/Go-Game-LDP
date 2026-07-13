package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.text.Text;

public class FimJogoController {

    public static int pontosPreto      = 0;
    public static int pontosBranco     = 0;
    public static int territorioPreto  = 0;
    public static int territorioBranco = 0;
    public static int capturasPreto    = 0;
    public static int capturasBranco   = 0;

    @FXML private Text txtVencedor;
    @FXML private Text txtDetalhesPreto;
    @FXML private Text txtDetalhesBranco;
    @FXML private Text txtPlacar;

    @FXML
    public void initialize() {
        txtDetalhesPreto.setText(
            "⬛ Preto — Território: " + territorioPreto
            + " | Capturas: " + capturasPreto
            + " | Total: " + pontosPreto
        );
        txtDetalhesBranco.setText(
            "⬜ Branco — Território: " + territorioBranco
            + " | Capturas: " + capturasBranco
            + " | Komi: 6.5 | Total: " + pontosBranco
        );
        txtPlacar.setText(pontosPreto + "  ×  " + pontosBranco);

        if (pontosPreto > pontosBranco) {
            txtVencedor.setText("⬛ Preto vence!");
            txtVencedor.setStyle("-fx-fill: #111111; -fx-font-size: 42px; -fx-font-family: Calibri; -fx-font-weight: bold;");
        } else if (pontosBranco > pontosPreto) {
            txtVencedor.setText("⬜ Branco vence!");
            txtVencedor.setStyle("-fx-fill: #555555; -fx-font-size: 42px; -fx-font-family: Calibri; -fx-font-weight: bold;");
        } else {
            txtVencedor.setText("Empate!");
            txtVencedor.setStyle("-fx-fill: #8B5E00; -fx-font-size: 42px; -fx-font-family: Calibri; -fx-font-weight: bold;");
        }
    }

    @FXML
    void handleJogarNovamente(ActionEvent event) {
        ConfiguracoesAudio.limparPartida();
        // Reinicia o servidor para evitar o bug de não-inicialização
        MultiploServidor.reiniciar();
        try {
            App.setRoot("tabuleiro");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleMenuPrincipal(ActionEvent event) {
        try {
            App.setRoot("janela");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
