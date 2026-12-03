package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class TelaInicial extends JFrame {

    public TelaInicial() {
        setTitle("Sistema de Armazenamento em Matriz de Caixas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel titulo = new JLabel("Escolha o tipo de acesso", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
        add(titulo, BorderLayout.NORTH);

        JButton botaoManutencao = new JButton("Manutenção");
        JButton botaoVisitante = new JButton("Visitante");

        JPanel painelBotoes = new JPanel(new GridLayout(2, 1, 10, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 80, 30, 80));
        painelBotoes.add(botaoManutencao);
        painelBotoes.add(botaoVisitante);
        add(painelBotoes, BorderLayout.CENTER);

        botaoManutencao.addActionListener(e -> {
            new TelaLogin().setVisible(true);
            dispose();
        });

        botaoVisitante.addActionListener(e -> {
            new TelaMatriz(false).setVisible(true);
            dispose();
        });
    }
}
