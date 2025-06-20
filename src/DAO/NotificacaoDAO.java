package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Notificacao;

public class NotificacaoDAO {
    private Connection conexao;

    public NotificacaoDAO(Connection conexao){
        this.conexao = conexao;
    }

    public void inserirNotificacao(int processoId, int usuarioId, String mensagem) throws SQLException{
        String sql = "INSERT INTO notificacoes_processos (processo_id, usuario_id, mensagem, visto) VALUES (?, ?, ?, false)";

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setInt(1, processoId);
            pstmt.setInt(2, usuarioId);
            pstmt.setString(3, mensagem);
            pstmt.executeUpdate();
        }
    }

    public List<Notificacao> listaNotificacoesNaoVistas(int usuarioId) throws SQLException{
        String sql = "SELECT * FROM notificacoes_processos WHERE usuario_id = ? AND visto = false";
        List<Notificacao> lista = new ArrayList<>();

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setInt(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                lista.add(new Notificacao(
                    rs.getInt("id"),
                    rs.getInt("processo_id"),
                    rs.getInt("usuario_id"),
                    rs.getString("mensagem"),
                    rs.getBoolean("visto")
                    ));
            }
        }
        return lista;
    }

    // Marca uma notificação específica como vista
    public void marcarComoVisto(int notificacaoId) throws SQLException{
        String sql = "UPDATE notificacoes_processos SET visto = true WHERE id = ?";
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setInt(1, notificacaoId);
            pstmt.executeUpdate();
        }
    }

    // Marca todas as notificações de um usuário como vistas
    public void marcarNotificacoesComoVistas(int usuarioId) throws SQLException {
        String sql = "UPDATE notificacoes_processos SET visto = true WHERE usuario_id = ?";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, usuarioId);
            pstmt.executeUpdate();
        }
    }

    // Retorna todas as notificações (vistas e não vistas) de um usuário
    public List<Notificacao> buscarNotificacaoPorUsuario(int usuarioId) throws SQLException {
        String sql = "SELECT * FROM notificacoes_processos WHERE usuario_id = ?";
        List<Notificacao> lista = new ArrayList<>();

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, usuarioId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                lista.add(new Notificacao(
                    rs.getInt("id"),
                    rs.getInt("processo_id"),
                    rs.getInt("usuario_id"),
                    rs.getString("mensagem"),
                    rs.getBoolean("visto")
                ));
            }
        }
        return lista;
    }

    public void deletarNotificacoesPorUsuario(int usuarioId) throws SQLException{
        String sql  = "DELETE FROM notificacoes_processos WHERE usuario_id = ?";
        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            pstmt.setInt(1, usuarioId);
            pstmt.executeUpdate();
        }
    }
}
