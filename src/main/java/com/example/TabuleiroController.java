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
    @FXML private Text txtMensagemErro; // <- novo campo no FXML

    private int passesSeguidos = 0;
    private int tamanho;
    private int[][] tabuleiro;
    private boolean vezPreto = true;
    private int capturasPreto = 0;
    private int capturasBranco = 0;

    private StringBuilder historicoStr = new StringBuilder();

    private int koX = -1;
    private int koY = -1;
    private boolean coordenadasAtivas = false;
    private boolean regrasSimplificadas = false; 

    
    private javafx.animation.PauseTransition erroTimer =
        new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));

    @FXML
    public void initialize() {
        erroTimer.setOnFinished(e -> txtMensagemErro.setText(""));

        ConfiguracoesAudio config = ConfiguracoesAudio.carregar();

        String servidor = (config.servidorIP != null && !config.servidorIP.isBlank())
                ? config.servidorIP.trim() : "localhost";
        com.example.MultiploCliente.iniciarConexao(servidor, this);

        this.tamanho = config.tamanhoTabuleiro;
        this.coordenadasAtivas = config.opcao2Ativa;
        this.regrasSimplificadas = config.opcao3Ativa; 

        textoModo.setText("囲碁 Go — Modo: " + tamanho + "x" + tamanho);

        if (config.matrizTabuleiro != null && config.matrizTabuleiro.length == tamanho) {
            this.tabuleiro = config.matrizTabuleiro;
            this.vezPreto = config.vezAtual.equals("PRETO");
            this.capturasPreto = config.capturasPreto;
            this.capturasBranco = config.capturasBranco;
            this.historicoStr.append(config.historicoJogadas);
            txtHistorico.setText(historicoStr.toString());
            rolarHistoricoParaBaixo();
        } else {
            this.tabuleiro = new int[tamanho][tamanho];
        }

        desenharGrade();
        atualizarInterface();
    }

    /** Mostra uma mensagem de erro na tela (desaparece após 3 segundos). */
    private void mostrarErro(String msg) {
        txtMensagemErro.setText(msg);
        erroTimer.playFromStart();
    }

    @FXML
    void handlePassarVez(ActionEvent event) {
        if (!eMinhaVez()) {
            mostrarErro("⚠ Não podes passar na vez do oponente!");
            return;
        }
        passesSeguidos++;
        com.example.MultiploCliente.enviarPassarVez();
        vezPreto = !vezPreto;
        atualizarTextoTurnoEBloqueio();
        verificarFimDePartida();
    }

    public void receberPassarVezRemoto() {
        passesSeguidos++;
        vezPreto = !vezPreto;
        atualizarTextoTurnoEBloqueio();
        verificarFimDePartida();
    }

    private boolean eMinhaVez() {
        int meuId = com.example.MultiploCliente.getJogadorID();
        if (meuId == 0 && vezPreto) return true;
        if (meuId == 1 && !vezPreto) return true;
        return false;
    }

    public void atualizarTextoTurnoEBloqueio() {
        int meuId = com.example.MultiploCliente.getJogadorID();
        String prefixoPapel = (meuId == 0) ? "[PRETAS] " : (meuId == 1) ? "[BRANCAS] " : "";
        if (eMinhaVez()) {
            textoModo.setText(prefixoPapel + "Sua vez");
            btnVez.setDisable(false);
        } else {
            textoModo.setText(prefixoPapel + "Vez do oponente");
            btnVez.setDisable(true);
        }
    }

    private void desenharGrade() {
        containerTabuleiro.getChildren().clear();
        double tamanhoPane = containerTabuleiro.getPrefWidth();
        double espacamento = tamanhoPane / (tamanho + 1);

        for (int i = 1; i <= tamanho; i++) {
            double offset = i * espacamento;
            Line hLine = new Line(espacamento, offset, tamanhoPane - espacamento, offset);
            hLine.setStroke(Color.BLACK);
            containerTabuleiro.getChildren().add(hLine);
            Line vLine = new Line(offset, espacamento, offset, tamanhoPane - espacamento);
            vLine.setStroke(Color.BLACK);
            containerTabuleiro.getChildren().add(vLine);

            if (coordenadasAtivas) {
                char letra = (char) ('A' + (i - 1));
                Text txtLetra = new Text(String.valueOf(letra));
                txtLetra.setFont(Font.font("Calibri", 14));
                txtLetra.setFill(Color.BLACK);
                txtLetra.setLayoutX(offset - 4);
                txtLetra.setLayoutY(espacamento / 2);
                containerTabuleiro.getChildren().add(txtLetra);

                int numeroLinha = tamanho - (i - 1);
                Text txtNumero = new Text(String.valueOf(numeroLinha));
                txtNumero.setFont(Font.font("Calibri", 14));
                txtNumero.setFill(Color.BLACK);
                txtNumero.setLayoutX(espacamento / 4);
                txtNumero.setLayoutY(offset + 5);
                containerTabuleiro.getChildren().add(txtNumero);
            }
        }

        for (int i = 0; i < tamanho; i++)
            for (int j = 0; j < tamanho; j++)
                if (tabuleiro[i][j] != 0)
                    adicionarPedraGrafica(i, j, tabuleiro[i][j] == 1, espacamento);

        for (int i = 0; i < tamanho; i++) {
            final int x = i;
            for (int j = 0; j < tamanho; j++) {
                final int y = j;
                if (tabuleiro[x][y] == 0) {
                    Circle cliqueRegiao = new Circle((i + 1) * espacamento, (j + 1) * espacamento, espacamento / 2.5);
                    cliqueRegiao.setFill(Color.TRANSPARENT);
                    cliqueRegiao.setOnMouseEntered(e -> {
                        if (tabuleiro[x][y] == 0 && (regrasSimplificadas || !(x == koX && y == koY)))
                            cliqueRegiao.setFill(Color.web(vezPreto ? "#00000055" : "#ffffff55"));
                    });
                    cliqueRegiao.setOnMouseExited(e -> cliqueRegiao.setFill(Color.TRANSPARENT));
                    cliqueRegiao.setOnMouseClicked(e -> {
                        if (!eMinhaVez()) {
                            mostrarErro("⚠ Não é a tua vez!");
                            return;
                        }
                        if (tabuleiro[x][y] != 0) return;
                        if (!regrasSimplificadas && x == koX && y == koY) {
                            mostrarErro("⚠ Jogada ilegal: Regra do KO!");
                            return;
                        }
                        passesSeguidos = 0;
                        txtMensagemErro.setText("");
                        com.example.MultiploCliente.enviarMovimento(x, y);
                        efetuarJogada(x, y, espacamento);
                    });
                    containerTabuleiro.getChildren().add(cliqueRegiao);
                }
            }
        }
    }

    private void efetuarJogada(int x, int y, double espacamento) {
        int jogadorAtual = vezPreto ? 1 : 2;
        tabuleiro[x][y] = jogadorAtual;

        int oponente = (jogadorAtual == 1) ? 2 : 1;
        int[][] direcoes = {{1,0},{-1,0},{0,1},{0,-1}};
        java.util.List<java.util.List<int[]>> gruposParaCapturar = new java.util.ArrayList<>();
        boolean[][] processadoOp = new boolean[tamanho][tamanho];

        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == oponente && !processadoOp[nx][ny]) {
                    java.util.List<int[]> grupoOp = new java.util.ArrayList<>();
                    java.util.Set<String> liberdadesOp = new java.util.HashSet<>();
                    buscarGrupoELiberdades(nx, ny, oponente, grupoOp, liberdadesOp, new boolean[tamanho][tamanho]);
                    for (int[] p : grupoOp) processadoOp[p[0]][p[1]] = true;
                    if (liberdadesOp.isEmpty()) gruposParaCapturar.add(grupoOp);
                }
            }
        }

        if (gruposParaCapturar.isEmpty() && !regrasSimplificadas) {
            java.util.List<int[]> grupoAtual = new java.util.ArrayList<>();
            java.util.Set<String> liberdadesAtuais = new java.util.HashSet<>();
            buscarGrupoELiberdades(x, y, jogadorAtual, grupoAtual, liberdadesAtuais, new boolean[tamanho][tamanho]);
            liberdadesAtuais.remove(x + "," + y);
            if (liberdadesAtuais.isEmpty()) {
                tabuleiro[x][y] = 0;
                mostrarErro("⚠ Jogada ilegal: Suicídio!");
                return;
            }
        }

        int totalCapturadas = 0;
        int ultimoXCap = -1, ultimoYCap = -1;
        for (java.util.List<int[]> grupo : gruposParaCapturar) {
            for (int[] peca : grupo) {
                if (tabuleiro[peca[0]][peca[1]] != 0) {
                    tabuleiro[peca[0]][peca[1]] = 0;
                    if (vezPreto) capturasPreto++; else capturasBranco++;
                    totalCapturadas++;
                    ultimoXCap = peca[0];
                    ultimoYCap = peca[1];
                }
            }
        }

        if (!regrasSimplificadas && totalCapturadas == 1) {
            java.util.List<int[]> grupoAtual = new java.util.ArrayList<>();
            java.util.Set<String> liberdadesAtual = new java.util.HashSet<>();
            buscarGrupoELiberdades(x, y, jogadorAtual, grupoAtual, liberdadesAtual, new boolean[tamanho][tamanho]);
            if (grupoAtual.size() == 1 && liberdadesAtual.size() == 1) { koX = ultimoXCap; koY = ultimoYCap; }
            else { koX = -1; koY = -1; }
        } else { koX = -1; koY = -1; }

        char coluna = (char) ('A' + x);
        int linha = tamanho - y;
        String jogada = (vezPreto ? "● " : "○ ") + coluna + linha + "\n";
        historicoStr.append(jogada);
        txtHistorico.setText(historicoStr.toString());
        rolarHistoricoParaBaixo();

        vezPreto = !vezPreto;
        atualizarTextoTurnoEBloqueio();
        ConfiguracoesAudio.salvarEstadoJogo(tamanho, vezPreto ? "PRETO" : "BRANCO",
                historicoStr.toString(), tabuleiro, capturasPreto, capturasBranco);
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

        int territorioPreto = 0, territorioBranco = 0;
        boolean[][] visitadoVazio = new boolean[tamanho][tamanho];
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] == 0 && !visitadoVazio[i][j]) {
                    java.util.List<int[]> zonaVazia = new java.util.ArrayList<>();
                    java.util.Set<Integer> coresAoRedor = new java.util.HashSet<>();
                    buscarTerritorio(i, j, zonaVazia, coresAoRedor, visitadoVazio);
                    if (coresAoRedor.size() == 1 && coresAoRedor.contains(1)) territorioPreto += zonaVazia.size();
                    else if (coresAoRedor.size() == 1 && coresAoRedor.contains(2)) territorioBranco += zonaVazia.size();
                }
            }
        }
        txtPontosPreto.setText("Preto: " + (territorioPreto + capturasPreto) + " pontos | " + capturasPreto + " peças capturadas");
        txtPontosBranco.setText("Branco: " + (territorioBranco + capturasBranco) + " pontos | " + capturasBranco + " peças capturadas");
    }

    private void buscarTerritorio(int x, int y, java.util.List<int[]> zonaVazia,
                                   java.util.Set<Integer> coresAoRedor, boolean[][] visitado) {
        visitado[x][y] = true;
        zonaVazia.add(new int[]{x, y});
        int[][] direcoes = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == 0) { if (!visitado[nx][ny]) buscarTerritorio(nx, ny, zonaVazia, coresAoRedor, visitado); }
                else coresAoRedor.add(tabuleiro[nx][ny]);
            }
        }
    }

    private void buscarGrupoELiberdades(int x, int y, int cor, java.util.List<int[]> grupo,
                                         java.util.Set<String> liberdades, boolean[][] visitado) {
        visitado[x][y] = true;
        grupo.add(new int[]{x, y});
        int[][] direcoes = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : direcoes) {
            int nx = x + d[0], ny = y + d[1];
            if (nx >= 0 && nx < tamanho && ny >= 0 && ny < tamanho) {
                if (tabuleiro[nx][ny] == 0) liberdades.add(nx + "," + ny);
                else if (tabuleiro[nx][ny] == cor && !visitado[nx][ny])
                    buscarGrupoELiberdades(nx, ny, cor, grupo, liberdades, visitado);
            }
        }
    }

    private void rolarHistoricoParaBaixo() {
        javafx.application.Platform.runLater(() -> { txtHistorico.selectEnd(); txtHistorico.deselect(); });
    }

    private void adicionarPedraGrafica(int x, int y, boolean isPreta, double espacamento) {
        Circle pedra = new Circle((x + 1) * espacamento, (y + 1) * espacamento, espacamento / 2.3);
        pedra.setFill(isPreta ? Color.BLACK : Color.WHITE);
        pedra.setStroke(Color.BLACK);
        containerTabuleiro.getChildren().add(pedra);
    }

    public void receberJogadaRemota(int x, int y) {
        double tamanhoPane = containerTabuleiro.getPrefWidth();
        double espacamento = tamanhoPane / (tamanho + 1);
        efetuarJogada(x, y, espacamento);
    }

    private void verificarFimDePartida() {
        if (passesSeguidos < 2) return;

        int territorioPreto = 0, territorioBranco = 0;
        boolean[][] visitadoVazio = new boolean[tamanho][tamanho];
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro[i][j] == 0 && !visitadoVazio[i][j]) {
                    java.util.List<int[]> zonaVazia = new java.util.ArrayList<>();
                    java.util.Set<Integer> coresAoRedor = new java.util.HashSet<>();
                    buscarTerritorio(i, j, zonaVazia, coresAoRedor, visitadoVazio);
                    if (coresAoRedor.size() == 1 && coresAoRedor.contains(1)) territorioPreto += zonaVazia.size();
                    else if (coresAoRedor.size() == 1 && coresAoRedor.contains(2)) territorioBranco += zonaVazia.size();
                }
            }
        }

        FimJogoController.pontosPreto      = territorioPreto  + capturasPreto;
        FimJogoController.pontosBranco     = territorioBranco + capturasBranco + 7;
        FimJogoController.territorioPreto  = territorioPreto;
        FimJogoController.territorioBranco = territorioBranco;
        FimJogoController.capturasPreto    = capturasPreto;
        FimJogoController.capturasBranco   = capturasBranco;

        ConfiguracoesAudio.limparPartida();
        try { App.setRoot("fimjogo"); } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    void voltarMenu(ActionEvent event) {
        try { App.setRoot("janela"); } catch (Exception e) { e.printStackTrace(); }
    }
}