package dao;

import java.sql.*;

public class ConexaoDB {
    private static ConexaoDB instancia;
    private Connection conexao;
    
    private static final String URL_DB = "jdbc:postgresql://localhost:5432/laboratorio_proteses";
    private static final String USER_DB = "postgres";
    private static final String PASSWORD_DB = "root";

    private ConexaoDB() {
        try {
            Class.forName("org.postgresql.Driver");
            this.conexao = DriverManager.getConnection(URL_DB, USER_DB, PASSWORD_DB);
            this.conexao.setAutoCommit(true);
            System.out.println("✓ Conexão com PostgreSQL estabelecida com sucesso!");
        } catch (ClassNotFoundException e) {
            System.err.println("✗ Driver PostgreSQL não encontrado: " + e.getMessage());
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("✗ Erro ao conectar ao banco de dados: " + e.getMessage());
            System.err.println("Verifique se o PostgreSQL está rodando e as credenciais estão corretas.");
            e.printStackTrace();
        }
    }

    public static ConexaoDB getInstance() {
        if (instancia == null) {
            instancia = new ConexaoDB();
        }
        return instancia;
    }

    public Connection getConexao() {
        try {
            if (conexao == null || conexao.isClosed()) {
                reconectar();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar conexão: " + e.getMessage());
            reconectar();
        }
        return conexao;
    }

    private void reconectar() {
        try {
            System.out.println("Tentando reconectar ao banco de dados...");
            this.conexao = DriverManager.getConnection(URL_DB, USER_DB, PASSWORD_DB);
            this.conexao.setAutoCommit(true);
            System.out.println("✓ Reconexão bem-sucedida!");
        } catch (SQLException e) {
            System.err.println("✗ Falha na reconexão: " + e.getMessage());
        }
    }

    public boolean testarConexao() {
        try {
            if (conexao != null && !conexao.isClosed()) {
                Statement stmt = conexao.createStatement();
                stmt.execute("SELECT 1");
                stmt.close();
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Erro ao testar conexão: " + e.getMessage());
        }
        return false;
    }

    public void desconectar() {
        if (conexao != null) {
            try {
                conexao.close();
                System.out.println("✓ Conexão com banco de dados fechada!");
            } catch (SQLException e) {
                System.err.println("✗ Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }

    public void executarScript(String script) {
        try (Statement stmt = conexao.createStatement()) {
            String[] statements = script.split(";");
            for (String statement : statements) {
                if (!statement.trim().isEmpty()) {
                    stmt.execute(statement.trim());
                }
            }
            System.out.println("✓ Script executado com sucesso!");
        } catch (SQLException e) {
            System.err.println("✗ Erro ao executar script: " + e.getMessage());
        }
    }
}