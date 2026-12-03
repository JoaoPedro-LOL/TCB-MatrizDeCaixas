package jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.Caixa;
import model.Matriz;

public class CaixaDAO {

    //lista só as caixas que estão dentro do tamanho atual da matriz
    public List<Caixa> listarDentroDaMatriz(Matriz matriz) {
        String sql = "SELECT linha, coluna, nome, informacao FROM CAIXA "
                + "WHERE id_matriz = ? AND linha <= ? AND coluna <= ?;";

        List<Caixa> lista = new ArrayList<>();

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, matriz.getIdMatriz());
            stmt.setInt(2, matriz.getLinhas());
            stmt.setInt(3, matriz.getColunas());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String nome = rs.getString("nome");
                    String informacao = rs.getString("informacao");
                    // o banco pode devolver null: troca por texto vazio
                    if (nome == null) {
                        nome = "";
                    }
                    if (informacao == null) {
                        informacao = "";
                    }
                    lista.add(new Caixa(matriz.getIdMatriz(), rs.getInt("linha"),
                            rs.getInt("coluna"), nome, informacao));
                }
            }

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
        }
        return lista;
    }

    //insere a caixa ou atualiza se ela já existir
    public boolean salvar(Caixa caixa) {
        String sql = "REPLACE INTO CAIXA (id_matriz, linha, coluna, nome, informacao) "
                + "VALUES (?, ?, ?, ?, ?);";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, caixa.getIdMatriz());
            stmt.setInt(2, caixa.getLinha());
            stmt.setInt(3, caixa.getColuna());
            stmt.setString(4, caixa.getNome());
            stmt.setString(5, caixa.getInformacao());
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
            return false;
        }
    }

    public boolean apagar(Caixa caixa) {
        String sql = "DELETE FROM CAIXA WHERE id_matriz = ? AND linha = ? AND coluna = ?;";

        try (Connection conexao = Conexao.getInstancia().conectar();
                PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, caixa.getIdMatriz());
            stmt.setInt(2, caixa.getLinha());
            stmt.setInt(3, caixa.getColuna());
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("não funciono");
            e.printStackTrace();
            return false;
        }
    }

    //pesquisa no nome e na informação sem diferenciar maiúsculas de minúsculas
    public List<Caixa> pesquisar(Matriz matriz, String texto) {
        String busca = texto.toLowerCase();
        List<Caixa> encontradas = new ArrayList<>();

        for (Caixa caixa : listarDentroDaMatriz(matriz)) {
            boolean noNome = caixa.getNome().toLowerCase().contains(busca);
            boolean naInfo = caixa.getInformacao().toLowerCase().contains(busca);
            if (noNome || naInfo) {
                encontradas.add(caixa);
            }
        }
        return encontradas;
    }
}
