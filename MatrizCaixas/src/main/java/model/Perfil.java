package model;

public class Perfil {

    private int idPerfil;
    private String nome;
    private String senha; // guarda o HASH SHA-256
    private int idMatriz;

    public Perfil(int idPerfil, String nome, String senha, int idMatriz) {
        this.idPerfil = idPerfil;
        this.nome = nome;
        this.senha = senha;
        this.idMatriz = idMatriz;
    }

    public int getIdPerfil() {
        return idPerfil;
    }

    public void setIdPerfil(int idPerfil) {
        this.idPerfil = idPerfil;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public int getIdMatriz() {
        return idMatriz;
    }

    public void setIdMatriz(int idMatriz) {
        this.idMatriz = idMatriz;
    }
}
