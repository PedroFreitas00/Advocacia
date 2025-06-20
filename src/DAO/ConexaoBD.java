package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Cria e retorna uma conexão com o banco de dados PostgreSQL
public class ConexaoBD {
    private static final String url = "jdbc:postgresql://localhost:5432/advocacia";
    private static final String usuario = "postgres";
    private static final String senha = "teste";

    public static Connection conectar() {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(url, usuario, senha);
        } catch (ClassNotFoundException e) {
            System.err.println("Erro: Driver JDBC não encontrado.");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.err.println("Erro: Driver JDBC do PostgreSQL não encontrado.");
            e.printStackTrace();
            return null;
        }
    }

    public static void fecharConexao(Connection conn){
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Erro ao fechar a conexão: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
