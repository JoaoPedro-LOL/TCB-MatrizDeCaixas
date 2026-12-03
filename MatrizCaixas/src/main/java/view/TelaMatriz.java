package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import jdbc.CaixaDAO;
import jdbc.MatrizDAO;
import jdbc.PerfilDAO;
import model.Caixa;
import model.Matriz;

public class TelaMatriz extends JFrame {

    private static final int TAMANHO_MINIMO = 1;
    private static final int TAMANHO_MAXIMO = 100;
    private static final int LARGURA_BOTAO = 80;
    private static final int ALTURA_BOTAO = 40;
    private static final Color COR_VAZIA = new Color(235, 235, 235);
    private static final Color COR_PREENCHIDA = new Color(173, 216, 230);
    private static final Color COR_DESTAQUE = new Color(255, 235, 59);

    private boolean manutencao; // true = Manutenção, false = Visitante
    private Matriz matriz;
    private Caixa[][] caixas; // caixas[linha][coluna]; posições começam em 1
    private boolean[][] destacadas; // true = caixa encontrada na pesquisa

    private MatrizDAO matrizDAO = new MatrizDAO();
    private CaixaDAO caixaDAO = new CaixaDAO();
    private PerfilDAO perfilDAO = new PerfilDAO();

    private JPanel painelGrade;
    private JTextField campoPesquisa;
    private JLabel labelStatus;

    public TelaMatriz(boolean manutencao) {
        this.manutencao = manutencao;

        setTitle(manutencao ? "Matriz de Caixas - Manutenção" : "Matriz de Caixas - Visitante");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        labelStatus = new JLabel(" ");
        labelStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        painelGrade = new JPanel();
        JScrollPane scroll = new JScrollPane(painelGrade);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getHorizontalScrollBar().setUnitIncrement(20);

        add(criarPainelTopo(), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(labelStatus, BorderLayout.SOUTH);

        carregarMatriz();
    }

    // ---------- Montagem da tela ----------

    private JPanel criarPainelTopo() {
        JPanel topo = new JPanel(new GridLayout(2, 1));

        // Linha 1: pesquisa (Manutenção e Visitante)
        campoPesquisa = new JTextField(25);
        JButton botaoPesquisar = new JButton("Pesquisar");
        JButton botaoLimpar = new JButton("Limpar pesquisa");

        JPanel linhaPesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaPesquisa.add(new JLabel("Pesquisar:"));
        linhaPesquisa.add(campoPesquisa);
        linhaPesquisa.add(botaoPesquisar);
        linhaPesquisa.add(botaoLimpar);

        botaoPesquisar.addActionListener(e -> pesquisar());
        campoPesquisa.addActionListener(e -> pesquisar());
        botaoLimpar.addActionListener(e -> limparPesquisa());

        //linha 2: botões de configuração (só a Manutenção vê) e botão de voltar
        JPanel linhaBotoes = new JPanel(new FlowLayout(FlowLayout.LEFT));

        if (manutencao) {
            JButton botaoTamanho = new JButton("Alterar tamanho da matriz");
            JButton botaoSenha = new JButton("Alterar senha");
            linhaBotoes.add(botaoTamanho);
            linhaBotoes.add(botaoSenha);
            botaoTamanho.addActionListener(e -> alterarTamanho());
            botaoSenha.addActionListener(e -> alterarSenha());
        }

        JButton botaoVoltar = new JButton("Voltar ao início");
        linhaBotoes.add(botaoVoltar);
        botaoVoltar.addActionListener(e -> {
            new TelaInicial().setVisible(true);
            dispose();
        });

        topo.add(linhaPesquisa);
        topo.add(linhaBotoes);
        return topo;
    }

    // ---------- Carregar e desenhar a matriz ---------

    //Busca a matriz e as caixas no banco e desenha a grade
    private void carregarMatriz() {
        matriz = matrizDAO.buscar();
        if (matriz == null) {
            mostrarErro();
            return;
        }

        caixas = new Caixa[matriz.getLinhas() + 1][matriz.getColunas() + 1];
        destacadas = new boolean[matriz.getLinhas() + 1][matriz.getColunas() + 1];

        for (Caixa caixa : caixaDAO.listarDentroDaMatriz(matriz)) {
            caixas[caixa.getLinha()][caixa.getColuna()] = caixa;
        }
        desenharGrade();
    }

    private void desenharGrade() {
        int linhas = matriz.getLinhas();
        int colunas = matriz.getColunas();

        painelGrade.removeAll();
        painelGrade.setLayout(new GridLayout(linhas, colunas, 2, 2));
        painelGrade.setPreferredSize(
                new Dimension(colunas * (LARGURA_BOTAO + 2), linhas * (ALTURA_BOTAO + 2)));

        for (int l = 1; l <= linhas; l++) {
            for (int c = 1; c <= colunas; c++) {
                painelGrade.add(criarBotao(l, c));
            }
        }

        painelGrade.revalidate();
        painelGrade.repaint();
        labelStatus.setText("Matriz " + linhas + " x " + colunas);
    }

    private JButton criarBotao(int linha, int coluna) {
        JButton botao = new JButton();
        botao.setMargin(new Insets(0, 0, 0, 0));
        botao.setFont(new Font("SansSerif", Font.PLAIN, 11));
        botao.setFocusPainted(false);
        botao.setToolTipText("Linha " + linha + ", Coluna " + coluna);

        Caixa caixa = caixas[linha][coluna];
        if (caixa == null) {
            botao.setText(linha + "," + coluna);
            botao.setBackground(COR_VAZIA);
        } else {
            botao.setText(caixa.getNome().isEmpty() ? "(sem nome)" : caixa.getNome());
            botao.setBackground(COR_PREENCHIDA);
        }

        if (destacadas[linha][coluna]) {
            botao.setBackground(COR_DESTAQUE);
        }

        botao.addActionListener(e -> abrirCaixa(linha, coluna));
        return botao;
    }

    // ---------- Abrir, salvar e apaga caixa ----------

    private void abrirCaixa(int linha, int coluna) {
        Caixa caixa = caixas[linha][coluna];
        String nomeAtual = (caixa == null) ? "" : caixa.getNome();
        String infoAtual = (caixa == null) ? "" : caixa.getInformacao();

        JTextField campoNome = new JTextField(nomeAtual, 25);
        JTextArea areaInfo = new JTextArea(infoAtual, 8, 25);
        areaInfo.setLineWrap(true);
        areaInfo.setWrapStyleWord(true);
        campoNome.setEditable(manutencao);
        areaInfo.setEditable(manutencao);

        JPanel painelNome = new JPanel(new BorderLayout(5, 5));
        painelNome.add(new JLabel("Nome:"), BorderLayout.WEST);
        painelNome.add(campoNome, BorderLayout.CENTER);

        JPanel painelInfo = new JPanel(new BorderLayout(5, 5));
        painelInfo.add(new JLabel("Informação:"), BorderLayout.NORTH);
        painelInfo.add(new JScrollPane(areaInfo), BorderLayout.CENTER);

        JPanel painelCampos = new JPanel(new BorderLayout(5, 10));
        painelCampos.add(painelNome, BorderLayout.NORTH);
        painelCampos.add(painelInfo, BorderLayout.CENTER);

        JPanel painel = new JPanel(new BorderLayout(5, 10));
        painel.add(new JLabel("Linha: " + linha + "     Coluna: " + coluna), BorderLayout.NORTH);
        painel.add(painelCampos, BorderLayout.CENTER);

        //o visitante: só visualiza
        if (!manutencao) {
            JOptionPane.showMessageDialog(this, painel, "Caixa", JOptionPane.PLAIN_MESSAGE);
            return;
        }

        //a manutenção: pode salvar ou apagar
        String[] opcoes = { "Salvar", "Apagar", "Cancelar" };
        int escolha = JOptionPane.showOptionDialog(this, painel, "Editar caixa",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);

        if (escolha == 0) {
            salvarCaixa(linha, coluna, campoNome.getText().trim(), areaInfo.getText().trim());
        } else if (escolha == 1) {
            apagarCaixa(linha, coluna);
        }
    }

    private void salvarCaixa(int linha, int coluna, String nome, String informacao) {
        if (nome.isEmpty() && informacao.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Digite um nome ou uma informação, ou use o botão Apagar.");
            return;
        }
        if (nome.length() > 100) {
            JOptionPane.showMessageDialog(this, "O nome pode ter no máximo 100 caracteres.");
            return;
        }

        Caixa nova = new Caixa(matriz.getIdMatriz(), linha, coluna, nome, informacao);

        if (caixaDAO.salvar(nova)) {
            caixas[linha][coluna] = nova;
            destacadas[linha][coluna] = false;
            desenharGrade();
        } else {
            mostrarErro();
        }
    }

    private void apagarCaixa(int linha, int coluna) {
        Caixa caixa = caixas[linha][coluna];
        if (caixa == null) {
            JOptionPane.showMessageDialog(this, "Esta caixa já está vazia.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(this,
                "Apagar os dados da caixa (" + linha + ", " + coluna + ")?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        if (caixaDAO.apagar(caixa)) {
            caixas[linha][coluna] = null;
            destacadas[linha][coluna] = false;
            desenharGrade();
        } else {
            mostrarErro();
        }
    }

    // ---------- Pesquisa ---------

    private void pesquisar() {
        String texto = campoPesquisa.getText().trim();
        if (texto.isEmpty()) {
            limparPesquisa();
            return;
        }

        destacadas = new boolean[matriz.getLinhas() + 1][matriz.getColunas() + 1];
        List<Caixa> encontradas = caixaDAO.pesquisar(matriz, texto);
        for (Caixa caixa : encontradas) {
            destacadas[caixa.getLinha()][caixa.getColuna()] = true;
        }

        desenharGrade();
        labelStatus.setText(labelStatus.getText() + "  |  Caixas encontradas: " + encontradas.size());
    }

    private void limparPesquisa() {
        campoPesquisa.setText("");
        destacadas = new boolean[matriz.getLinhas() + 1][matriz.getColunas() + 1];
        desenharGrade();
    }

    // --------- Funções só da Manutenção ----------

    private void alterarTamanho() {
        JTextField campoLinhas = new JTextField(String.valueOf(matriz.getLinhas()), 5);
        JTextField campoColunas = new JTextField(String.valueOf(matriz.getColunas()), 5);

        JPanel painel = new JPanel(new GridLayout(2, 2, 5, 5));
        painel.add(new JLabel("Linhas (1 a 100):"));
        painel.add(campoLinhas);
        painel.add(new JLabel("Colunas (1 a 100):"));
        painel.add(campoColunas);

        int resposta = JOptionPane.showConfirmDialog(this, painel, "Alterar tamanho da matriz",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int novasLinhas = Integer.parseInt(campoLinhas.getText().trim());
            int novasColunas = Integer.parseInt(campoColunas.getText().trim());

            if (!tamanhoValido(novasLinhas) || !tamanhoValido(novasColunas)) {
                JOptionPane.showMessageDialog(this, "Linhas e colunas devem estar entre 1 e 100.");
                return;
            }

            boolean diminuiu = novasLinhas < matriz.getLinhas() || novasColunas < matriz.getColunas();

            if (matrizDAO.atualizarTamanho(matriz.getIdMatriz(), novasLinhas, novasColunas)) {
                campoPesquisa.setText("");
                carregarMatriz();
                if (diminuiu) {
                    JOptionPane.showMessageDialog(this,
                            "Os dados das caixas que ficaram fora da matriz foram mantidos no banco.");
                }
            } else {
                mostrarErro();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Digite apenas números inteiros.");
        }
    }

    private boolean tamanhoValido(int valor) {
        return valor >= TAMANHO_MINIMO && valor <= TAMANHO_MAXIMO;
    }

    private void alterarSenha() {
        JPasswordField campoSenha = new JPasswordField(15);
        JPasswordField campoConfirmacao = new JPasswordField(15);

        JPanel painel = new JPanel(new GridLayout(2, 2, 5, 5));
        painel.add(new JLabel("Nova senha:"));
        painel.add(campoSenha);
        painel.add(new JLabel("Repita a senha:"));
        painel.add(campoConfirmacao);

        int resposta = JOptionPane.showConfirmDialog(this, painel, "Alterar senha",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }

        String senha = new String(campoSenha.getPassword());
        String confirmacao = new String(campoConfirmacao.getPassword());

        if (senha.length() < 4) {
            JOptionPane.showMessageDialog(this, "A senha deve ter no mínimo 4 caracteres.");
            return;
        }
        if (!senha.equals(confirmacao)) {
            JOptionPane.showMessageDialog(this, "As senhas digitadas não são iguais.");
            return;
        }

        if (perfilDAO.alterarSenha(senha)) {
            JOptionPane.showMessageDialog(this, "Senha alterada com sucesso!");
        } else {
            mostrarErro();
        }
    }

    private void mostrarErro() {
        JOptionPane.showMessageDialog(this,
                "Não foi possível acessar o banco de dados. Veja os detalhes no console.",
                "Erro", JOptionPane.ERROR_MESSAGE);
    }
}
