package model;

public class Caixa {

    private int idMatriz;
    private int linha;
    private int coluna;
    private String nome;
    private String informacao;

    public Caixa(int idMatriz, int linha, int coluna, String nome, String informacao) {
        this.idMatriz = idMatriz;
        this.linha = linha;
        this.coluna = coluna;
        this.nome = nome;
        this.informacao = informacao;
    }

    public int getIdMatriz() {
        return idMatriz;
    }

    public void setIdMatriz(int idMatriz) {
        this.idMatriz = idMatriz;
    }

    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setColuna(int coluna) {
        this.coluna = coluna;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getInformacao() {
        return informacao;
    }

    public void setInformacao(String informacao) {
        this.informacao = informacao;
    }
}
