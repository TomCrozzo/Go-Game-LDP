package com.example;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class TabuleiroController {

    @FXML private Pane containerTabuleiro;
    @FXML private Text textoModo;
    @FXML private Button btnVez;
    @FXML private Text txtPontosPreto;
    @FXML private Text txtPontosBranco;
    @FXML private TextArea txtHistorico;

    private int tamanho; 
    private int[][] tabuleiro; // 0 = Vazio, 1 = Preto, 2 = Branco
    private boolean vezPreto = true;
    

    private StringBuilder historicoStr = new StringBuilder();

    // VARIÁVEIS PARA GERIR A REGRA DO KO
    private int koX = -1;
    private int koY = -1;
    private boolean coordenadasAtivas = false;

    @FXML
    public void initialize() {
        ConfiguracoesAudio config = ConfiguracoesAudio.carregar();
        this.tamanho = config.tamanhoTabuleiro;
        this.coordenadasAtivas = config.opcao2Ativa; // Carrega se as coordenadas devem aparecer

        textoModo.setText("囲碁 Go — Modo: " + tamanho + "x" + tamanho);

        // Se houver jogo salvo, carrega-o. Caso contrário, inicia do zero.
        if (config.matrizTabuleiro != null && config.matrizTabuleiro.length == tamanho) {
            this.tabuleiro = config.matrizTabuleiro;
            this.vezPreto = config.vezAtual.equals("PRETO");
            this.historicoStr.append(config.historicoJogadas);
            txtHistorico.setText(historicoStr.toString());
        } else {
            this.tabuleiro = new int[tamanho][tamanho];
        }

        desenharGrade();
    }

    private void desenharGrade() {
        containerTabuleiro.getChildren().clear();
        double tamanhoPane = containerTabuleiro.getPrefWidth();
        double espacamento = tamanhoPane / (tamanho + 1);

        // Desenhar Linhas da Grade
        for (int i = 1; i <= tamanho; i++) {
            double offset = i * espacamento;
            
            // Linhas Horizontais
            Line hLine = new Line(espacamento, offset, tamanhoPane - espacamento, offset);
            hLine.setStroke(Color.BLACK);
            containerTabuleiro.getChildren().add(hLine);

            // Linhas Verticais
            Line vLine = new Line(offset, espacamento, offset, tamanhoPane - espacamento);
            vLine.setStroke(Color.BLACK);
            containerTabuleiro.getChildren().add(vLine);

            // DESENHAR LETRAS E NÚMEROS DAS COORDENADAS (Se ativo no JSON)
            if (coordenadasAtivas) {
                // Letras no topo (Eixo X)
                char letra = (char) ('A' + (i - 1));
                Text txtLetra = new Text(String.valueOf(letra));
                txtLetra.setFont(Font.font("Calibri", 14));
                txtLetra.setFill(Color.BLACK);
                txtLetra.setLayoutX(offset - 4);
                txtLetra.setLayoutY(espacamento / 2);
                containerTabuleiro.getChildren().add(txtLetra);

                // Números na lateral esquerda (Eixo Y - Invertido tradicional do Go)
                int numeroLinha = tamanho - (i - 1);
                Text txtNumero = new Text(String.valueOf(numeroLinha));
                txtNumero.setFont(Font.font("Calibri", 14));
                txtNumero.setFill(Color.BLACK);
                txtNumero.setLayoutX(espacamento / 4);
                txtNumero.setLayoutY(offset + 5);
                containerTabuleiro.getChildren().add(txtNumero);
            }
        }

        // Renderizar pedras existentes
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] != 0) {
                    adicionarPedraGrafica(i, j, tabuleiro[i][j] == 1, espacamento);
                }
            }
        }

    }

  
    private void adicionarPedraGrafica(int x, int y, boolean isPreta, double espacamento) {
        Circle pedra = new Circle((x + 1) * espacamento, (y + 1) * espacamento, espacamento / 2.3);
        pedra.setFill(isPreta ? Color.BLACK : Color.WHITE);
        pedra.setStroke(Color.BLACK);
        containerTabuleiro.getChildren().add(pedra);
    }

    private void verificarCapturas(int x, int y) {
        int oponente = vezPreto ? 2 : 1;
        int[][] direcoes = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        
        boolean[][] processado = new boolean[tamanho][tamanho];
        
        int totalPedrasCapturadasNestaJogada = 0;
        int ultimoXCapturado = -1;
        int ultimoYCapturado = -1;

        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];
            
            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == oponente && !processado[nx][ny]) {
                    
                    java.util.List<int[]> grupo = new java.util.ArrayList<>();
                    java.util.Set<String> liberdades = new java.util.HashSet<>();
                    
                    // CORREÇÃO: Apenas a chamada correta ao teu método DFS
                    buscarGrupoELiberdades(nx, ny, oponente, grupo, liberdades, new boolean[tamanho][tamanho]);
                    
                    for (int[] peca : grupo) {
                        processado[peca[0]][peca[1]] = true;
                    }

                    if (liberdades.isEmpty()) {
                        for (int[] peca : grupo) {
                            tabuleiro[peca[0]][peca[1]] = 0; 
                            
                            totalPedrasCapturadasNestaJogada++;
                            ultimoXCapturado = peca[0];
                            ultimoYCapturado = peca[1];
                        }
                    }
                }
            }
        }

        // VALIDAÇÃO DA REGRA DO KO
        if (totalPedrasCapturadasNestaJogada == 1) {
            java.util.List<int[]> grupoAtual = new java.util.ArrayList<>();
            java.util.Set<String> liberdadesAtual = new java.util.HashSet<>();
            buscarGrupoELiberdades(x, y, tabuleiro[x][y], grupoAtual, liberdadesAtual, new boolean[tamanho][tamanho]);
            
            if (liberdadesAtual.size() == 1) {
                koX = ultimoXCapturado;
                koY = ultimoYCapturado;
            } else {
                koX = -1;
                koY = -1;
            }
        } else {
            koX = -1;
            koY = -1;
        }
    }

    private void buscarGrupoELiberdades(int x, int y, int cor, java.util.List<int[]> grupo, java.util.Set<String> liberdades, boolean[][] visitado) {
        visitado[x][y] = true;
        grupo.add(new int[]{x, y});

        int[][] direcoes = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];

            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == 0) {
                    liberdades.add(nx + "," + ny);
                } else if (tabuleiro[nx][ny] == cor && !visitado[nx][ny]) {
                    buscarGrupoELiberdades(nx, ny, cor, grupo, liberdades, visitado);
                }
            }
        }
    }


}