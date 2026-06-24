package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.net.URL;

public class HomeScreenController {
    
    @FXML
    public void initialize() {
        ConfiguracoesAudio configSalva = ConfiguracoesAudio.carregar();

        
        if (definicoesController.getMediaPlayer() == null) {
            try {
                URL resource = getClass().getResource("/com/example/soundtrack.mp3");
                if (resource != null) {
                    Media media = new Media(resource.toExternalForm());
                    MediaPlayer mp = new MediaPlayer(media);
                    mp.setCycleCount(MediaPlayer.INDEFINITE);
                    
                    // Aplica o volume guardado
                    mp.setVolume(configSalva.volume / 100.0);
                    
                    // Guarda o reprodutor na variável estática global
                    definicoesController.setMediaPlayer(mp);
                    
                    // Toca imediatamente se estiver ativo no JSON
                    if (configSalva.somAtivo) {
                        mp.play();
                    }
                }
            } catch (Exception e) {
                System.out.println("Erro ao carregar áudio na HomeScreen: " + e.getMessage());
            }
        }
    }
    
    @FXML
    void Regra(ActionEvent event) {
        try {
            App.setRoot("regras");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void Definicoes(ActionEvent event) {
        try {
            App.setRoot("definicoes");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void Sair(ActionEvent event) {
        System.exit(0);
    }

    @FXML
    void handleNovaPartida(ActionEvent event) {
        ConfiguracoesAudio.limparPartida();
        try {
            App.setRoot("tabuleiro");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleContinuarJogo(ActionEvent event) {
        try {
            App.setRoot("tabuleiro");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleJogarEmRede(ActionEvent event) {
        try {
            App.setRoot("conexao");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    }
