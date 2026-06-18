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
    private int capturasPreto = 0;
    private int capturasBranco = 0;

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
            this.capturasPreto = config.capturasPreto;
            this.capturasBranco = config.capturasPreto;
            this.historicoStr.append(config.historicoJogadas);
            txtHistorico.setText(historicoStr.toString());
            rolarHistoricoParaBaixo();
        } else {
            this.tabuleiro = new int[tamanho][tamanho];
        }

        desenharGrade();
        atualizarInterface();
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
        // Camada invisível de botões de clique nas interseções
        for (int i = 0; i < tamanho; i++) {
            final int x = i;
            for (int j = 0; j < tamanho; j++) {
                final int y = j;

                if (tabuleiro[x][y] == 0) {
                    Circle cliqueRegiao = new Circle((i + 1) * espacamento, (j + 1) * espacamento, espacamento / 2.5);
                    cliqueRegiao.setFill(Color.TRANSPARENT);
                    cliqueRegiao.setOnMouseEntered(e -> { 
                        if(tabuleiro[x][y] == 0 && !(x == koX && y == koY)) {
                            cliqueRegiao.setFill(Color.web(vezPreto ? "#00000055" : "#ffffff55")); 
                        }
                    });
                    cliqueRegiao.setOnMouseExited(e -> cliqueRegiao.setFill(Color.TRANSPARENT));

                    cliqueRegiao.setOnMouseClicked(e -> {
                        // Verifica se a jogada está bloqueada pelo KO
                        if (x == koX && y == koY) {
                            System.out.println("Jogada ilegal: Regra do KO impede jogar aqui neste turno!");
                            return; 
                        }
                        efetuarJogada(x, y, espacamento);
                    });
                    containerTabuleiro.getChildren().add(cliqueRegiao);
                }
            }
        }

    }
      private void efetuarJogada(int x, int y, double espacamento) {
        int jogadorAtual = vezPreto ? 1 : 2;

        // 1. Simula a jogada temporariamente para validação completa
        tabuleiro[x][y] = jogadorAtual;

        // 2. Descobre se a jogada captura algum grupo do oponente
        int oponente = (jogadorAtual == 1) ? 2 : 1;
        int[][] direcoes = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        java.util.List<java.util.List<int[]>> gruposParaCapturar = new java.util.ArrayList<>();
        boolean[][] processadoOp = new boolean[tamanho][tamanho];

        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == oponente && !processadoOp[nx][ny]) {
                    java.util.List<int[]> grupoOp = new java.util.ArrayList<>();
                    java.util.Set<String> liberdadesOp = new java.util.HashSet<>();
                    buscarGrupoELiberdades(nx, ny, oponente, grupoOp, liberdadesOp, new boolean[tamanho][tamanho]);
                    
                    // CORRIGIDO: mudado de groupOp para grupoOp
                    for (int[] p : grupoOp) processadoOp[p[0]][p[1]] = true;

                    // Se o grupo do oponente ficou com 0 liberdades, será capturado
                    if (liberdadesOp.isEmpty()) {
                        gruposParaCapturar.add(grupoOp);
                    }
                }
            }
        }
        // 3. Se não capturou ninguém, verifica se o próprio grupo do jogador ficou sem liberdades (Suicídio)
        if (gruposParaCapturar.isEmpty()) {
            java.util.List<int[]> grupoAtual = new java.util.ArrayList<>();
            java.util.Set<String> liberdadesAtuais = new java.util.HashSet<>();
            buscarGrupoELiberdades(x, y, jogadorAtual, grupoAtual, liberdadesAtuais, new boolean[tamanho][tamanho]);
            
            // CORREÇÃO: Remove o próprio ponto jogado da lista de liberdades calculadas (autoverificação fantasma)
            liberdadesAtuais.remove(x + "," + y);

            if (liberdadesAtuais.isEmpty()) {
                tabuleiro[x][y] = 0; // Desfaz imediatamente a simulação
                System.out.println("Jogada ilegal: O grupo não possui liberdades (Suicídio)!");
                return; // Bloqueia e aborta a jogada
            }
        }

        // 4. Processa as capturas confirmadas (se existirem) e calcula o KO
        int totalPedrasCapturadas = 0;
        int ultimoXCapturado = -1;
        int ultimoYCapturado = -1;

        for (java.util.List<int[]> grupo : gruposParaCapturar) {
            for (int[] peca : grupo) {
                if (tabuleiro[peca[0]][peca[1]] != 0) { 
                    tabuleiro[peca[0]][peca[1]] = 0; 
                    if (vezPreto) capturasPreto++; else capturasBranco++;
                    totalPedrasCapturadas++;
                    ultimoXCapturado = peca[0];
                    ultimoYCapturado = peca[1];
                }
            }
        }

        // 5. Validação da Regra do KO baseada no estado atual do grupo que acabou de jogar
        if (totalPedrasCapturadas == 1) {
            java.util.List<int[]> grupoAtual = new java.util.ArrayList<>();
            java.util.Set<String> liberdadesAtual = new java.util.HashSet<>();
            buscarGrupoELiberdades(x, y, jogadorAtual, grupoAtual, liberdadesAtual, new boolean[tamanho][tamanho]);
            
            if (grupoAtual.size() == 1 && liberdadesAtual.size() == 1) {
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

        // 6. Registo em Notação de Coordenadas e finalização da jogada real
        char coluna = (char) ('A' + x);
        int linha = tamanho - y;
        String jogada = (vezPreto ? "● " : "○ ") + coluna + linha + "\n";
        historicoStr.append(jogada);
        txtHistorico.setText(historicoStr.toString());
        rolarHistoricoParaBaixo(); 

        // Alternar Turno
        vezPreto = !vezPreto;

        // Salvar automático no JSON
        ConfiguracoesAudio.salvarEstadoJogo(tamanho, vezPreto ? "PRETO" : "BRANCO", historicoStr.toString(), tabuleiro, capturasPreto, capturasBranco);

        // Redesenhar e Atualizar Interface
        desenharGrade();
        atualizarInterface();
    }
    private void atualizarInterface() {
        if (vezPreto) {
            btnVez.setText("VEZ: PRETO");
            btnVez.setStyle("-fx-background-color: #222222; -fx-text-fill: white; -fx-font-size: 25px; -fx-font-family: calibri; -fx-font-weight: bold; -fx-background-radius: 30;");
        } else {
            btnVez.setText("VEZ: BRANCO");
            btnVez.setStyle("-fx-background-color: #ffffff; -fx-text-fill: black; -fx-font-size: 25px; -fx-font-family: calibri; -fx-font-weight: bold; -fx-background-radius: 30;");
        }

        int territorioPreto = 0;
        int territorioBranco = 0;
        boolean[][] visitadoVazio = new boolean[tamanho][tamanho];

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] == 0 && !visitadoVazio[i][j]) {
                    java.util.List<int[]> zonaVazia = new java.util.ArrayList<>();
                    java.util.Set<Integer> coresAoRedor = new java.util.HashSet<>();

                    buscarTerritorio(i, j, zonaVazia, coresAoRedor, visitadoVazio);

                    if (coresAoRedor.size() == 1 && coresAoRedor.contains(1)) {
                        territorioPreto += zonaVazia.size();
                    } 
                    else if (coresAoRedor.size() == 1 && coresAoRedor.contains(2)) {
                        territorioBranco += zonaVazia.size();
                    }
                }
            }
        }

        int pontosP = territorioPreto + capturasPreto;
        int pontosB = territorioBranco + capturasBranco;

        txtPontosPreto.setText("Preto: " + pontosP + " pontos | " + capturasPreto + " peças capturadas");
        txtPontosBranco.setText("Branco: " + pontosB + " pontos | " + capturasBranco + " peças capturadas");
    }

    private void buscarTerritorio(int x, int y, java.util.List<int[]> zonaVazia, java.util.Set<Integer> coresAoRedor, boolean[][] visitado) {
        visitado[x][y] = true;
        zonaVazia.add(new int[]{x, y});

        int[][] direcoes = {{1,0}, {-1,0}, {0,1}, {0,-1}};
        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];

            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == 0) {
                    if (!visitado[nx][ny]) {
                        buscarTerritorio(nx, ny, zonaVazia, coresAoRedor, visitado);
                    }
                } else {
                    coresAoRedor.add(tabuleiro[nx][ny]);
                }
            }
        }
    }

    private void rolarHistoricoParaBaixo() {
        javafx.application.Platform.runLater(() -> {
            txtHistorico.selectEnd();
            txtHistorico.deselect();
        });
    }

    @FXML
    void handleDesistir(ActionEvent event) {
        ConfiguracoesAudio.limparPartida();
        voltarMenu(event);
    }

    @FXML
    void voltarMenu(ActionEvent event) {
        try {
            App.setRoot("janela");
        } catch (Exception e) {
            e.printStackTrace();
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