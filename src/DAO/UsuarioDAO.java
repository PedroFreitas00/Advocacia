package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import Util.HashUtil;
import model.Usuario;

public class UsuarioDAO {

    private Connection conexao;

    public UsuarioDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public int inserirUsuario(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios (nome, telefone, endereco, idade, nome_usuario, senha, tipo)" +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        int idGerado = -1;

        try (PreparedStatement stmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getTelefone());
            stmt.setString(3, usuario.getEndereco());
            stmt.setInt(4, usuario.getIdade());
            stmt.setString(5, usuario.getNomeUsuario());
            
            String senhaHash = HashUtil.gerarMD5(usuario.getSenha());
            stmt.setString(6, senhaHash);
            stmt.setString(7, usuario.getTipo());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGerado = rs.getInt(1);
                    }
                }
            } else {
                throw new SQLException("Falha ao inserir usuário, nenhuma linha afetada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inserir usuário: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        return idGerado;
    }

    public Usuario buscarUsuarioPorLogin(String nomeUsuario, String senhaTexto) throws SQLException{
        String sql = "SELECT id, nome, telefone, endereco, idade, nome_usuario, senha, tipo FROM usuarios WHERE nome_usuario = ? AND senha = ?";
        Usuario usuario = null;

        try (PreparedStatement stmt = conexao.prepareStatement(sql)){
            String senhaHashComparacao = HashUtil.gerarMD5(senhaTexto);
            stmt.setString(1, nomeUsuario);
            stmt.setString(2, senhaHashComparacao);
            
            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    usuario = new Usuario(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("telefone"),
                        rs.getString("endereco"),
                        rs.getInt("idade"),
                        rs.getString("nome_usuario"),
                        rs.getString("senha"),
                        rs.getString("tipo")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por login: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        return usuario;
    }
}
