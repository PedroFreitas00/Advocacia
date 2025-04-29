package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import DAO.ConexaoBD;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/TipoUsuario.fxml"));
            Scene scene = new Scene(loader.load());
            primaryStage.setTitle("Sistema de Advocacia");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        criarAdminPadrao();
        launch(args);

        Connection conexao = ConexaoBD.conectar();
    
       if(conexao != null){
        System.out.println("Conectado");
       }else{
            System.out.println("Falha na conexao");
       }
    }

    public static void criarAdminPadrao(){
        try {
            Connection conn = ConexaoBD.conectar();
            String verificaSQL = "SELECT * FROM usuarios WHERE nome_usuario = 'admin'";
            PreparedStatement checkStmt = conn.prepareStatement(verificaSQL);
            ResultSet rs = checkStmt.executeQuery();

            if(!rs.next()){
                String insertSQL = "INSERT INTO usuarios (nome_usuario, senha, tipo) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
                insertStmt.setString(1, "admin");
                insertStmt.setString(2, "admin123");
                insertStmt.setString(3, "admin");
                insertStmt.executeUpdate();
                insertStmt.close();
                System.out.println("Admin padrão criado!");
            }else{
                System.out.println("Admin já existe.");
            }

            rs.close();;
            checkStmt.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("Erro ao criar admin padrao: " + e.getMessage());
        }
    }
}
