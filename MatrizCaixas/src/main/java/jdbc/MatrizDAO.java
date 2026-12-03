package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import model.Matriz;

public class MatrizDAO {

    public static final int ID_PADRAO = 1;

    //cria a matriz 30x30 se ela ainda não existir
    public void criarMatrizInicial() {
        if (buscar() != null) {
            return;
        }

        String sql = "INSERT INTO MATRIZ (id_matriz, linhas, colunas) VALUES (?, ?, ?);";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, ID_PADRAO);
            stmt.setInt(2, 30);
            stmt.setInt(3, 30);
            stmt.executeUpdate();

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
        }
    }

    //Devolve a matriz ou null se não existir
    public Matriz buscar() {
        String sql = "SELECT id_matriz, linhas, colunas FROM MATRIZ WHERE id_matriz = ?;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, ID_PADRAO);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Matriz(rs.getInt("id_matriz"),
                            rs.getInt("linhas"), rs.getInt("colunas"));
                }
            }

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
        }
        return null;
    }

    //só muda as dimensões. As caixas da tabela CAIXA não são apagadas.
    public boolean atualizarTamanho(int idMatriz, int linhas, int colunas) {
        String sql = "UPDATE MATRIZ SET linhas = ?, colunas = ? WHERE id_matriz = ?;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, linhas);
            stmt.setInt(2, colunas);
            stmt.setInt(3, idMatriz);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
            return false;
        }
    }
}
