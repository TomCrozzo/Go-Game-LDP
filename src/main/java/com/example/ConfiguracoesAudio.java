package com.example;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class ConfiguracoesAudio {
    // Configurações de áudio e app
    public double volume = 50.0;
    public boolean somAtivo = true;
    public boolean opcao2Ativa = false; // Coordenadas
    public boolean opcao3Ativa = false; // Regras simplificadas

    // Endereço do servidor a que este cliente se liga (porta fica fixa em 1234)
    public String servidorIP = "localhost";

    // Estado do Jogo para Persistência
    public int tamanhoTabuleiro = 9; // 9, 13 ou 19
    public String vezAtual = "PRETO";
    public String historicoJogadas = "";
    public int[][] matrizTabuleiro = null; // 0 = vazio, 1 = Preto, 2 = Branco
    public int capturasPreto = 0;
    public int capturasBranco = 0;

    private static final String FILE_PATH = "config_jogo.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static ConfiguracoesAudio carregar() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return new ConfiguracoesAudio(); // Retorna valores padrão
        }
        try (FileReader reader = new FileReader(file)) {
            return gson.fromJson(reader, ConfiguracoesAudio.class);
        } catch (Exception e) {
            return new ConfiguracoesAudio();
        }
    }

    public static void guardar(double volume, boolean somAtivo, boolean op2, boolean op3) {
        ConfiguracoesAudio config = carregar();
        config.volume = volume;
        config.somAtivo = somAtivo;
        config.opcao2Ativa = op2;
        config.opcao3Ativa = op3;
        salvarFicheiro(config);
    }

    public static void salvarEstadoJogo(int tamanho, String vez, String historico, int[][] tabuleiro, int capPreto, int capBranco) {
        ConfiguracoesAudio config = carregar();
        config.tamanhoTabuleiro = tamanho;
        config.vezAtual = vez;
        config.historicoJogadas = historico;
        config.matrizTabuleiro = tabuleiro;
        config.capturasPreto = capPreto;
        config.capturasBranco = capBranco;
        salvarFicheiro(config);
    }

    public static void guardarServidorIP(String ip) {
        ConfiguracoesAudio config = carregar();
        config.servidorIP = (ip == null || ip.isBlank()) ? "localhost" : ip.trim();
        salvarFicheiro(config);
    }

    public static void limparPartida() {
        ConfiguracoesAudio config = carregar();
        config.vezAtual = "PRETO";
        config.historicoJogadas = "";
        config.matrizTabuleiro = null; // Força uma nova criação
        config.capturasPreto = 0;
        config.capturasBranco = 0;
        salvarFicheiro(config);
    }

    private static void salvarFicheiro(ConfiguracoesAudio config) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(config, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}