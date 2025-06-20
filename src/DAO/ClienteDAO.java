package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Cliente;
import model.ListaCliente;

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

    // Lista clientes com filtros opcionais de ID, nome e idade
    public List<ListaCliente> listarClientes(Integer idFiltro, String nomeFiltro, Integer idadeFiltro) throws SQLException{
        StringBuilder sqBuilder = new StringBuilder("SELECT id, nome, idade, telefone, endereco ")
                                                    .append("FROM usuarios ")
                                                    .append("WHERE tipo = 'cliente'");
        List<String> condicoes = new ArrayList<>();
        List<Object> parametros = new ArrayList<>();
        
        if(idFiltro != null && idFiltro > 0){
            condicoes.add("id = ?");
            parametros.add(idFiltro);
        }

        if(nomeFiltro != null && !nomeFiltro.trim().isEmpty()){
            condicoes.add("nome ILIKE ('%' || ? || '%')");
            parametros.add(nomeFiltro.trim());
        }

        if(idadeFiltro != null && idadeFiltro > 0){
            condicoes.add("idade = ?");
            parametros.add(idadeFiltro);
        }

        if(!condicoes.isEmpty()){
            sqBuilder.append(" AND ").append(String.join(" AND ", condicoes));
        }

        List<ListaCliente> listaCliente = new ArrayList<>();
        ResultSet rs = null;

        try (PreparedStatement pstmt = conexao.prepareStatement(sqBuilder.toString())){
            for(int i = 0; i < parametros.size(); i++){
                pstmt.setObject(i + 1, parametros.get(i));
            }
            
            rs = pstmt.executeQuery();

            while(rs.next()){
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                int idade = rs.getInt("idade");
                String telefone = rs.getString("telefone");
                String endereco = rs.getString("endereco");

                ListaCliente cliente = new ListaCliente(id, nome, idade, telefone, endereco);
                listaCliente.add(cliente);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar clientes: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }finally{
            if(rs != null){
                try {
                    rs.close();
                } catch (Exception e) {
                    System.err.println("Erro ao fechar ResultSet: " + e.getMessage());
                }
            }
        }
        return listaCliente;
    }
    
    // Lista todos os clientes (sem filtro)
    public List<ListaCliente> listarTodosClientes() throws SQLException{
        return listarClientes(null, null, null);
    }
}
