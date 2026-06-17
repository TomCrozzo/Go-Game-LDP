package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class definicoesController {

    @FXML private ToggleButton toggleSom;
    @FXML private ToggleButton toggleOpcao2;
    @FXML private ToggleButton toggleOpcao3;
    @FXML private Slider sliderVolume;

    private static MediaPlayer mediaPlayer;

    @FXML
    public void initialize() {
        // 1. Carregar as configurações salvas do ficheiro JSON
        ConfiguracoesAudio configSalva = ConfiguracoesAudio.carregar();

        // 2. Aplicar os valores guardados aos componentes do JavaFX
        sliderVolume.setValue(configSalva.volume);
        toggleSom.setSelected(configSalva.somAtivo);
        toggleOpcao2.setSelected(configSalva.opcao2Ativa); // Aplicado
        toggleOpcao3.setSelected(configSalva.opcao3Ativa); // Aplicado

        // 3. Inicializar o MediaPlayer
        if (mediaPlayer == null) {
            try {
                URL resource = getClass().getResource("/com/example/soundtrack.mp3");
                if (resource != null) {
                    Media media = new Media(resource.toExternalForm());
                    mediaPlayer = new MediaPlayer(media);
                    mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
                }
            } catch (Exception e) {
                System.out.println("Erro ao carregar áudio: " + e.getMessage());
            }
        }

        // 4. Configurar o estado inicial do som
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(configSalva.volume / 100.0);
            if (configSalva.somAtivo) {
                mediaPlayer.play();
            } else {
                mediaPlayer.pause();
            }
        }

        // 5. Definir o estilo visual correto dos toggles baseado no seu estado carregado
        atualizarEstiloToggle(toggleSom, toggleSom.isSelected());
        atualizarEstiloToggle(toggleOpcao2, toggleOpcao2.isSelected());
        atualizarEstiloToggle(toggleOpcao3, toggleOpcao3.isSelected());
        
        sliderVolume.setDisable(!toggleSom.isSelected());

        // 6. Listener do Slider atualizado para salvar o estado de todos os botões
        sliderVolume.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newValue.doubleValue() / 100.0);
            }
            // Guarda tudo ao arrastar o volume
            ConfiguracoesAudio.guardar(newValue.doubleValue(), toggleSom.isSelected(), toggleOpcao2.isSelected(), toggleOpcao3.isSelected());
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
        // Guarda as alterações incluindo o novo estado do som
        ConfiguracoesAudio.guardar(sliderVolume.getValue(), ativo, toggleOpcao2.isSelected(), toggleOpcao3.isSelected());
    }

    @FXML
    void handleToggleOpcao2(ActionEvent event) {
        boolean ativa = toggleOpcao2.isSelected();
        atualizarEstiloToggle(toggleOpcao2, ativa);
        
        // Guarda as alterações incluindo o novo estado da opção 2
        ConfiguracoesAudio.guardar(sliderVolume.getValue(), toggleSom.isSelected(), ativa, toggleOpcao3.isSelected());
    }

    @FXML
    void handleToggleOpcao3(ActionEvent event) {
        boolean ativa = toggleOpcao3.isSelected();
        atualizarEstiloToggle(toggleOpcao3, ativa);
        
        // Guarda as alterações incluindo o novo estado da opção 3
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
            App.setRoot("janela");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}