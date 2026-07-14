package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.media.MediaPlayer;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;

public class definicoesController {

    // mostra as informações das regras ao cliclar na interrogação

    private void mostrarInfo(String titulo, String mensagem) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    @FXML
    void mostrarInfoTamanho(MouseEvent event) {
        mostrarInfo("Tamanho do Tabuleiro",
            "Define o tamanho da grade de jogo:\n\n" +
            "• 9x9 (Iniciante) — partidas curtas, ótimo para aprender.\n" +
            "• 13x13 (Intermédio) — equilíbrio entre duração e estratégia.\n" +
            "• 19x19 (Padrão) — tamanho oficial usado em competições.");
    }

    @FXML
    void mostrarInfoSom(MouseEvent event) {
        mostrarInfo("Som do Jogo",
            "Ativa ou desativa a música e os efeitos sonoros do jogo. " +
            "Quando desativado, o controlo de volume fica bloqueado até " +
            "voltares a ativar o som.");
    }

    @FXML
    void mostrarInfoCoordenadas(MouseEvent event) {
        mostrarInfo("Mostrar Coordenadas",
            "Quando ativado, mostra as letras (colunas) e os números (linhas) " +
            "à volta do tabuleiro, facilitando identificar cada interseção " +
            "durante o jogo.");
    }

    @FXML
    void mostrarInfoRegrasSimplificadas(MouseEvent event) {
        mostrarInfo("Regras Simplificadas",
            "Ativa um modo mais permissivo, pensado para iniciantes:\n\n" +
            "• A regra de suicídio deixa de ser aplicada — podes jogar numa " +
            "posição sem liberdades.\n" +
            "• A regra de KO deixa de ser aplicada — podes recapturar " +
            "imediatamente numa situação de KO.\n\n" +
            "Recomendado apenas para quem ainda está a aprender o jogo.");
    }

    @FXML
    void mostrarInfoVolume(MouseEvent event) {
        mostrarInfo("Volume do Jogo",
            "Ajusta o volume da música e dos efeitos sonoros. " +
            "Só fica disponível quando o \"Som do Jogo\" está ativado.");
    }

    @FXML private ToggleButton toggleSom;
    @FXML private ToggleButton toggleOpcao2;
    @FXML private ToggleButton toggleOpcao3;
    @FXML private ToggleGroup grupoDefinicoes;
    @FXML private Slider sliderVolume;

    // Mantido estático para partilha global
    private static MediaPlayer mediaPlayer;

    public static MediaPlayer getMediaPlayer() { return mediaPlayer; }
    public static void setMediaPlayer(MediaPlayer mp) { mediaPlayer = mp; }

    @FXML
    public void initialize() {
        ConfiguracoesAudio configSalva = ConfiguracoesAudio.carregar();

        // 1. Sincroniza a interface com os valores guardados
        sliderVolume.setValue(configSalva.volume);
        toggleSom.setSelected(configSalva.somAtivo);
        toggleOpcao2.setSelected(configSalva.opcao2Ativa); 
        toggleOpcao3.setSelected(configSalva.opcao3Ativa); 

        // 2. Se o mediaPlayer já existe (veio da Home), apenas atualiza o volume atual da tela
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(configSalva.volume / 100.0);
        }

        atualizarEstiloToggle(toggleSom, toggleSom.isSelected());
        atualizarEstiloToggle(toggleOpcao2, toggleOpcao2.isSelected());
        atualizarEstiloToggle(toggleOpcao3, toggleOpcao3.isSelected());
        
        sliderVolume.setDisable(!toggleSom.isSelected());

        // Listener do Slider para alterar o volume em tempo real
        sliderVolume.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newValue.doubleValue() / 100.0);
            }
            ConfiguracoesAudio.guardar(newValue.doubleValue(), toggleSom.isSelected(), toggleOpcao2.isSelected(), toggleOpcao3.isSelected());
        });

        grupoDefinicoes.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle != null) {
                RadioButton rb = (RadioButton) newToggle;
                int novoTamanho = 9;
                if (rb.getText().contains("13x13")) novoTamanho = 13;
                else if (rb.getText().contains("19x19")) novoTamanho = 19;
                
                ConfiguracoesAudio config = ConfiguracoesAudio.carregar();
                config.tamanhoTabuleiro = novoTamanho;
                config.matrizTabuleiro = null; 
                
                ConfiguracoesAudio.salvarEstadoJogo(
                    config.tamanhoTabuleiro, config.vezAtual, config.historicoJogadas, 
                    config.matrizTabuleiro, config.capturasPreto, config.capturasBranco
                );
            }
        });
    }

    @FXML
    void handleToggleSom(ActionEvent event) {
        boolean ativo = toggleSom.isSelected();
        atualizarEstiloToggle(toggleSom, ativo);
        sliderVolume.setDisable(!ativo);

        if (mediaPlayer != null) {
            if (ativo) {
                mediaPlayer.play();
            } else {
                mediaPlayer.pause();
            }
        }
        ConfiguracoesAudio.guardar(sliderVolume.getValue(), ativo, toggleOpcao2.isSelected(), toggleOpcao3.isSelected());
    }

    @FXML
    void handleToggleOpcao2(ActionEvent event) {
        boolean ativa = toggleOpcao2.isSelected();
        atualizarEstiloToggle(toggleOpcao2, ativa);
        ConfiguracoesAudio.guardar(sliderVolume.getValue(), toggleSom.isSelected(), ativa, toggleOpcao3.isSelected());
    }

    @FXML
    void handleToggleOpcao3(ActionEvent event) {
        boolean ativa = toggleOpcao3.isSelected();
        atualizarEstiloToggle(toggleOpcao3, ativa);
        ConfiguracoesAudio.guardar(sliderVolume.getValue(), toggleSom.isSelected(), toggleOpcao2.isSelected(), ativa);
    }

    private void atualizarEstiloToggle(ToggleButton btn, boolean ligado) {
        if (ligado) {
            btn.setStyle("-fx-background-radius: 20; -fx-background-color: #6bb143; -fx-text-fill: white; -fx-alignment: CENTER_RIGHT; -fx-font-weight: bold; -fx-padding: 0 10 0 0;");
            btn.setText("●");
        } else {
            btn.setStyle("-fx-background-radius: 20; -fx-background-color: #555555; -fx-text-fill: #dddddd; -fx-alignment: CENTER_LEFT; -fx-font-weight: bold; -fx-padding: 0 0 0 10;");
            btn.setText("●");
        }
    }

    @FXML
    void voltarMenu(ActionEvent event) {
        try {
            App.setRoot("janela"); // Ou "HomeScreen" consoante o nome do teu fxml inicial
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}