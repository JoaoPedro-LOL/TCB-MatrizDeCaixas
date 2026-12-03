package br.edu.ifpr;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import jdbc.Conexao;
import jdbc.MatrizDAO;
import jdbc.PerfilDAO;
import view.TelaInicial;

public class Main {
    public static void main(String[] args) {

        //deixa as cores dos botões funcionarem em qualquer sistema
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Não foi possível mudar o visual, usando o padrão.");
        }

        //na primeira execução cria as tabelas, a matriz 30x30 e os perfis
        try {
            Conexao.criarTabelas();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao preparar o banco de dados:\n" + e.getMessage()
                            + "\n\nVerifique se o MySQL está ligado e se o usuário e a senha da classe Conexao estão certos.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        new MatrizDAO().criarMatrizInicial();
        new PerfilDAO().criarPerfisIniciais();

        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}
