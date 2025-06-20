package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Util.HashUtil;

public class AdminDAO {
 
    
    public static void criarAdminPadrao() {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        ResultSet rs = null;
        PreparedStatement insertStmt = null;

        try {
            conn = ConexaoBD.conectar();
            if (conn == null) {
                System.err.println("Não foi possível conectar ao banco para criar admin padrão.");
                return;
            }

            String verificaSQL = "SELECT nome_usuario FROM usuarios WHERE nome_usuario = 'admin'";
            checkStmt = conn.prepareStatement(verificaSQL);
            rs = checkStmt.executeQuery();

            if (!rs.next()) { 
                String senhaAdmin = "admin123";
                String senhaMD5 = HashUtil.gerarMD5(senhaAdmin);

                
                String insertSQL = "INSERT INTO usuarios (nome, telefone, endereco, idade, nome_usuario, senha, tipo) VALUES (?, ?, ?, ?, ?, ?, ?)";
                insertStmt = conn.prepareStatement(insertSQL);
                
                insertStmt.setString(1, "Administrador Padrao");
                insertStmt.setString(2, "999999999");
                insertStmt.setString(3, "Rua do Admin, 123");
                insertStmt.setInt(4, 30);
                insertStmt.setString(5, "admin");
                insertStmt.setString(6, senhaMD5);
                insertStmt.setString(7, "admin");

                insertStmt.executeUpdate();
                System.out.println("Admin padrão criado com sucesso!");
            } else {
                System.out.println("Admin padrão já existe.");
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados ao criar admin padrão: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Erro inesperado ao criar admin padrão: " + e.getMessage());
            e.printStackTrace();
        } finally {

            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (insertStmt != null) insertStmt.close();
                if (conn != null) conn.close(); 
            } catch (SQLException e) {
                System.err.println("Erro ao fechar recursos na criação do admin: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
