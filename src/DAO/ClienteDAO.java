package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import model.Cliente;

public class ClienteDAO {

    private Connection conexao;

    public ClienteDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public boolean inserirCliente(Cliente cliente) throws SQLException{
        String sql = "INSERT INTO clientes (id) VALUES (?)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setInt(1, cliente.getId());

            int linhasAfetadas = pstmt.executeUpdate();

            return linhasAfetadas > 0;
        }catch(SQLException e){
            System.err.println("Erro ao inserir cliente: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    

}
