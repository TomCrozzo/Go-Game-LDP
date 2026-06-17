package com.example;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ConfiguracoesAudio {
    
    private static final String CAMINHO_ARQUIVO = "config.json";

    // Valores padrão
    public double volume = 50.0;
    public boolean somAtivo = false;
    public boolean opcao2Ativa = false; // Novo
    public boolean opcao3Ativa = false; // Novo

    // Método atualizado para guardar todas as definições
    public static void guardar(double volume, boolean somAtivo, boolean opcao2Ativa, boolean opcao3Ativa) {
        String json = "{\n" +
                      "  \"volume\": " + volume + ",\n" +
                      "  \"somAtivo\": " + somAtivo + ",\n" +
                      "  \"opcao2Ativa\": " + opcao2Ativa + ",\n" +
                      "  \"opcao3Ativa\": " + opcao3Ativa + "\n" +
                      "}";
        try (FileWriter file = new FileWriter(CAMINHO_ARQUIVO)) {
            file.write(json);
            file.flush();
        } catch (IOException e) {
            System.out.println("Erro ao guardar o ficheiro de configuração: " + e.getMessage());
        }
    }

    // Método atualizado para carregar todas as definições
    public static ConfiguracoesAudio carregar() {
        ConfiguracoesAudio config = new ConfiguracoesAudio();
        File arquivo = new File(CAMINHO_ARQUIVO);

        if (!arquivo.exists()) {
            return config;
        }

        try {
            String conteudo = new String(Files.readAllBytes(Paths.get(CAMINHO_ARQUIVO)));
            
            config.volume = Double.parseDouble(buscarValorJson(conteudo, "volume"));
            config.somAtivo = Boolean.parseBoolean(buscarValorJson(conteudo, "somAtivo"));
            config.opcao2Ativa = Boolean.parseBoolean(buscarValorJson(conteudo, "opcao2Ativa")); // Novo
            config.opcao3Ativa = Boolean.parseBoolean(buscarValorJson(conteudo, "opcao3Ativa")); // Novo
            
        } catch (Exception e) {
            System.out.println("Erro ao ler ficheiro JSON, usando valores padrão: " + e.getMessage());
        }
        return config;
    }

    private static String buscarValorJson(String json, String chave) {
        int indexChave = json.indexOf("\"" + chave + "\"");
        if (indexChave == -1) return "";
        
        int indexDoisPontos = json.indexOf(":", indexChave);
        int indexVirgula = json.indexOf(",", indexDoisPontos);
        if (indexVirgula == -1) {
            indexVirgula = json.indexOf("}", indexDoisPontos);
        }
        
        return json.substring(indexDoisPontos + 1, indexVirgula).replace("\"", "").trim();
    }
}