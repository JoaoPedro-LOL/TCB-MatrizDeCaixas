package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

import jdbc.PerfilDAO;

public class TelaLogin extends JFrame {

    private JPasswordField campoSenha;
    private PerfilDAO perfilDAO = new PerfilDAO();

    public TelaLogin() {
        setTitle("Login - Manutenção");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Acesso da Manutenção", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(titulo, BorderLayout.NORTH);

        campoSenha = new JPasswordField(15);
        JPanel painelCampo = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        painelCampo.add(new JLabel("Senha:"));
        painelCampo.add(campoSenha);
        add(painelCampo, BorderLayout.CENTER);

        JButton botaoEntrar = new JButton("Entrar");
        JButton botaoVoltar = new JButton("Voltar");
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        painelBotoes.add(botaoEntrar);
        painelBotoes.add(botaoVoltar);
        add(painelBotoes, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(botaoEntrar); // Enter aciona o botão pra entrar

        botaoEntrar.addActionListener(e -> entrar());
        botaoVoltar.addActionListener(e -> {
            new TelaInicial().setVisible(true);
            dispose();
        });
    }

    private void entrar() {
        String senha = new String(campoSenha.getPassword());

        if (perfilDAO.verificarSenha(senha)) {
            new TelaMatriz(true).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Senha incorreta.", "Erro", JOptionPane.ERROR_MESSAGE);
            campoSenha.setText("");
        }
    }
}
