package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDAO {
 
    
    public static void criarAdminPadrao() {
        try {
            Connection conn = ConexaoBD.conectar();
            String verificaSQL = "SELECT * FROM usuarios WHERE nome_usuario = 'admin'";
            PreparedStatement checkStmt = conn.prepareStatement(verificaSQL);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                String insertSQL = "INSERT INTO usuarios (nome_usuario, senha, tipo) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
                insertStmt.setString(1, "admin");
                insertStmt.setString(2, "admin123");
                insertStmt.setString(3, "admin");
                insertStmt.executeUpdate();
                insertStmt.close();
                System.out.println("Admin padrão criado!");
            } else {
                System.out.println("Admin já existe.");
            }

            rs.close();
            ;
            checkStmt.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Erro ao criar admin padrao: " + e.getMessage());
        }
    }
}
