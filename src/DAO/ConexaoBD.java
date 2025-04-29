package DAO;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConexaoBD {
    private static final String url = "jdbc:mysql://localhost:3306/advocacia";
    private static final String usuario = "root";
    private static final String senha = "localhostheidi";    

    public static Connection conectar(){
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (Exception e) {
            System.out.println("Erro ao conectar ao banco " + e.getMessage());
            return null;
        }
    }
}
