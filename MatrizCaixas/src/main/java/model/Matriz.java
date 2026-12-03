package model;

public class Matriz {

    private int idMatriz;
    private int linhas;
    private int colunas;

    public Matriz(int idMatriz, int linhas, int colunas) {
        this.idMatriz = idMatriz;
        this.linhas = linhas;
        this.colunas = colunas;
    }

    public int getIdMatriz() {
        return idMatriz;
    }

    public void setIdMatriz(int idMatriz) {
        this.idMatriz = idMatriz;
    }

    public int getLinhas() {
        return linhas;
    }

    public void setLinhas(int linhas) {
        this.linhas = linhas;
    }

    public int getColunas() {
        return colunas;
    }

    public void setColunas(int colunas) {
        this.colunas = colunas;
    }
}
