package jdbc;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import model.Perfil;

public class PerfilDAO {

    //senha inicial 
    public static final String SENHA_INICIAL = "1234";

    private static final String NOME_MANUTENCAO = "Manutencao";
    private static final String NOME_VISITANTE = "Visitante";

    //cria os dois perfis na primeira execução
    public void criarPerfisIniciais() {
        if (contar() > 0) {
            return;
        }
        inserir(new Perfil(1, NOME_MANUTENCAO, gerarHash(SENHA_INICIAL), MatrizDAO.ID_PADRAO));
        inserir(new Perfil(2, NOME_VISITANTE, null, MatrizDAO.ID_PADRAO)); // visitante não tem senha
    }

    private int contar() {
        String sql = "SELECT COUNT(*) FROM PERFIL;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt(1);

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
            return 0;
        }
    }

    public void inserir(Perfil perfil) {
        String sql = "INSERT INTO PERFIL (id_perfil, nome, senha, id_matriz) VALUES (?, ?, ?, ?);";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, perfil.getIdPerfil());
            stmt.setString(2, perfil.getNome());
            stmt.setString(3, perfil.getSenha());
            stmt.setInt(4, perfil.getIdMatriz());
            stmt.executeUpdate();

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
        }
    }

    //compara o hash da senha digitada com o hash guardado no banco
    public boolean verificarSenha(String senhaDigitada) {
        String sql = "SELECT senha FROM PERFIL WHERE nome = ?;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, NOME_MANUTENCAO);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String hashGuardado = rs.getString("senha");
                    return gerarHash(senhaDigitada).equals(hashGuardado);
                }
            }

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
        }
        return false;
    }

    public boolean alterarSenha(String novaSenha) {
        String sql = "UPDATE PERFIL SET senha = ? WHERE nome = ?;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, gerarHash(novaSenha));
            stmt.setString(2, NOME_MANUTENCAO);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
            return false;
        }
    }

    //transforma o texto em SHA-256 ( é os 64 caracteres hexadecimais)
    public static String gerarHash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 não está disponível", e);
        }
    }
}
