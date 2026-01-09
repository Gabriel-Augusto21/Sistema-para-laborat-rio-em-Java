package dao;

import java.sql.*;

/**
 * Classe responsável pela conexão com o banco de dados PostgreSQL
 * Implementa padrão Singleton para garantir uma única instância
 * @author Laboratório de Próteses
 */
public class ConexaoDB {
    private static ConexaoDB instancia;
    private Connection conexao;
    
    // Configurações do banco de dados
    private static final String URL_DB = "jdbc:postgresql://localhost:5432/laboratorio_proteses";
    private static final String USER_DB = "postgres";
    private static final String PASSWORD_DB = "root";

    /**
     * Construtor privado para implementar Singleton
     */
    private ConexaoDB() {
        try {
            // Carrega o driver PostgreSQL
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

    /**
     * Obtém a instância única da conexão (Singleton)
     * @return instância de ConexaoDB
     */
    public static ConexaoDB getInstance() {
        if (instancia == null) {
            instancia = new ConexaoDB();
        }
        return instancia;
    }

    /**
     * Retorna a conexão ativa com o banco de dados
     * @return Connection ativa
     */
    public Connection getConexao() {
        try {
            // Verifica se a conexão está válida
            if (conexao == null || conexao.isClosed()) {
                reconectar();
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar conexão: " + e.getMessage());
            reconectar();
        }
        return conexao;
    }

    /**
     * Reconecta ao banco de dados em caso de desconexão
     */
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

    /**
     * Testa a conexão com o banco de dados
     * @return true se conectado com sucesso, false caso contrário
     */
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

    /**
     * Fecha a conexão com o banco de dados
     */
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

    /**
     * Executa um script SQL (com múltiplas statements)
     * @param script conteúdo do script SQL
     */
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