package jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {

    
    // createDatabaseIfNotExist=true cria o banco de "matriz_caixas" se ele ainda não existi
    private String URL = "jdbc:mysql://localhost:3306/matriz_caixas?createDatabaseIfNotExist=true";
    private String USUARIO = "aluno";
    private String SENHA = "aluno";

    public static Conexao getInstancia() {
        return new Conexao();
    }

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    // Cria as três tabelas se elas ainda não existirem
    public static void criarTabelas() throws SQLException {
        String tabelaMatriz = "CREATE TABLE IF NOT EXISTS MATRIZ ("
                + "id_matriz INT PRIMARY KEY, "
                + "linhas INT NOT NULL, "
                + "colunas INT NOT NULL)";

        String tabelaPerfil = "CREATE TABLE IF NOT EXISTS PERFIL ("
                + "id_perfil INT PRIMARY KEY, "
                + "nome VARCHAR(20) NOT NULL, "
                + "senha CHAR(64), "
                + "id_matriz INT NOT NULL, "
                + "FOREIGN KEY (id_matriz) REFERENCES MATRIZ(id_matriz))";

        String tabelaCaixa = "CREATE TABLE IF NOT EXISTS CAIXA ("
                + "id_matriz INT NOT NULL, "
                + "linha INT NOT NULL, "
                + "coluna INT NOT NULL, "
                + "nome VARCHAR(100), "
                + "informacao TEXT, "
                + "PRIMARY KEY (id_matriz, linha, coluna), "
                + "FOREIGN KEY (id_matriz) REFERENCES MATRIZ(id_matriz))";

        try (Connection conexao = getInstancia().conectar();
                Statement stmt = conexao.createStatement()) {
            stmt.execute(tabelaMatriz);
            stmt.execute(tabelaPerfil);
            stmt.execute(tabelaCaixa);
        }
    }
}
