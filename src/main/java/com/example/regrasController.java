package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.application.Platform;

public class regrasController {

    @FXML private Text textoRegra1;
    @FXML private Text textoRegra2;
    @FXML private Text textoRegra3;
    @FXML private Text textoRegra4;
    @FXML private Text textoRegra5;
    @FXML private Text textoRegra6;

    // FXML dos Círculos e Números para Ocultar
    @FXML private Circle noCirculo4;
    @FXML private Text noTexto4;
    @FXML private Circle noCirculo5;
    @FXML private Text noTexto5;
    @FXML private Circle noCirculo6;
    @FXML private Text noTexto6;

    // FXML dos Botões
    @FXML private ToggleButton btnBasico;
    @FXML private ToggleButton btnCaptura;
    @FXML private ToggleButton btnPontuacao;
    @FXML private ToggleButton btnKo;

    private ToggleGroup grupoRegras;

    @FXML
    public void initialize() {
        grupoRegras = new ToggleGroup();
        btnBasico.setToggleGroup(grupoRegras);
        btnCaptura.setToggleGroup(grupoRegras);
        btnPontuacao.setToggleGroup(grupoRegras);
        btnKo.setToggleGroup(grupoRegras);

        // CORREÇÃO: Executa a primeira renderização logo após a janela carregar por completo,
        // evitando que o JavaFX quebre silenciosamente por falta de sincronia dos IDs.
        Platform.runLater(() -> {
            clicouBasico(null);
        });
    }

    @FXML
    void voltarMenu(ActionEvent event) {
        try {
            App.setRoot("janela");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    void clicouBasico(ActionEvent event) {
        // Garante que o botão fica selecionado visualmente se o evento vier de outra transição
        btnBasico.setSelected(true);
        
        textoRegra1.setText("O tabuleiro é uma grade de 19×19 linhas.");
        textoRegra2.setText("Dois jogadores se alternam: Preto joga primeiro.");
        textoRegra3.setText("Pedras são colocadas nas interseções das linhas.");
        textoRegra4.setText("Um grupo de pedras sem 'liberdades' é capturado.");
        textoRegra5.setText("Objetivo: cercar mais território que o adversário.");
        textoRegra6.setText("Komi: Branco recebe 6,5 pontos de compensação.");
        
        atualizarCoresEVisibilidade(btnBasico, true, true, true);
    }

    @FXML
    void clicouCaptura(ActionEvent event) {
        textoRegra1.setText("Uma pedra é capturada quando perde todas as liberdades.");
        textoRegra2.setText("As liberdades são as interseções vazias adjacentes.");
        textoRegra3.setText("Pedras capturadas são removidas do tabuleiro.");
        textoRegra4.setText("Elas contam como pontos para quem as capturou.");
        textoRegra5.setText(""); 
        textoRegra6.setText("");
        
        atualizarCoresEVisibilidade(btnCaptura, true, false, false);
    }

    @FXML
    void clicouPontuacao(ActionEvent event) {
        textoRegra1.setText("A pontuação final define o vencedor do jogo.");
        textoRegra2.setText("Conta-se o número de interseções vazias cercadas.");
        textoRegra3.setText("Soma-se as pedras capturadas ao longo da partida.");
        textoRegra4.setText("O jogador Branco soma o valor do Komi à sua pontuação.");
        textoRegra5.setText("");
        textoRegra6.setText("");
        
        atualizarCoresEVisibilidade(btnPontuacao, true, false, false);
    }

    @FXML
    void clicouKo(ActionEvent event) {
        textoRegra1.setText("A regra de KO impede repetições infinitas de jogadas.");
        textoRegra2.setText("Não se pode capturar de volta imediatamente numa situação de KO.");
        textoRegra3.setText("É preciso fazer uma jogada em outro lugar antes.");
        textoRegra4.setText(""); 
        textoRegra5.setText("");
        textoRegra6.setText("");
        
        atualizarCoresEVisibilidade(btnKo, false, false, false);
    }

    private void atualizarCoresEVisibilidade(ToggleButton botaoSelecionado, boolean r4, boolean r5, boolean r6) {
        // 1. Controla o que aparece e some na tela
        if (noCirculo4 != null) noCirculo4.setVisible(r4); 
        if (noTexto4 != null) noTexto4.setVisible(r4);
        if (noCirculo5 != null) noCirculo5.setVisible(r5); 
        if (noTexto5 != null) noTexto5.setVisible(r5);
        if (noCirculo6 != null) noCirculo6.setVisible(r6); 
        if (noTexto6 != null) noTexto6.setVisible(r6);

        // 2. Reseta o estilo de todos os botões para Cinza Escuro
        String estiloPadrao = "-fx-background-color: #333333; -fx-font-family: calibri; -fx-font-size: 25; -fx-cursor: hand; -fx-text-fill: white;";
        if (btnBasico != null) btnBasico.setStyle(estiloPadrao);
        if (btnCaptura != null) btnCaptura.setStyle(estiloPadrao);
        if (btnPontuacao != null) btnPontuacao.setStyle(estiloPadrao);
        if (btnKo != null) btnKo.setStyle(estiloPadrao);

        // 3. Aplica o fundo BRANCO e texto ESCURO apenas no botão que está ativo
        if (botaoSelecionado != null) {
            botaoSelecionado.setStyle("-fx-background-color: #ffffff; -fx-font-family: calibri; -fx-font-size: 25; -fx-cursor: hand; -fx-text-fill: #333333;");
        }
    }
}