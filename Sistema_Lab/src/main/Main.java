package main;

import javax.swing.*;
import view.JanelaPrincipal;
import dao.ConexaoDB;

public class Main {
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Erro ao configurar Look and Feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            ConexaoDB conexao = ConexaoDB.getInstance();
            
            if (conexao.testarConexao()) {
                System.out.println("✓ Banco de dados conectado com sucesso!");
                
                JanelaPrincipal janela = new JanelaPrincipal();
                janela.setLocationRelativeTo(null);
                janela.setVisible(true);
                
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    conexao.desconectar();
                }));
            } else {
                System.err.println("✗ Falha ao conectar com o banco de dados!");
                JOptionPane.showMessageDialog(
                    null,
                    "Erro ao conectar com o banco de dados PostgreSQL.\n\n" +
                    "Verifique se o PostgreSQL está rodando e se os dados de conexão estão corretos.\n" +
                    "Padrão: localhost:5432 | usuário: postgres | senha: postgres",
                    "Erro de Conexão",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}