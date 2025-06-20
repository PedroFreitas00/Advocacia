package model.Util;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import DAO.NotificacaoDAO;
import model.Notificacao;

public class NotificacaoUtil {

    // Exibe todas as notificações não vistas do usuário e marca como vistas
    public static void exibirNotificacoes(int usuarioId, Connection conn){
        try{
            NotificacaoDAO notificacaoDAO = new NotificacaoDAO(conn);

            List<Notificacao> notificacoes = notificacaoDAO.listaNotificacoesNaoVistas(usuarioId);
        
            if(notificacoes.isEmpty()){
                return;
            }

            for(Notificacao notificacao : notificacoes){
                MensagemUtil.exibirAviso(notificacao.getMensagem());
            }

            notificacaoDAO.marcarNotificacoesComoVistas(usuarioId);
        }catch(SQLException e){
            System.err.println("Erro ao buscar notificações: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Verifica todas as notificações do usuário, exibe em uma mensagem única e apaga do banco
    public void verificarNotificacoes(Connection conn, int usuarioId){
        try {
            NotificacaoDAO notificacaoDAO = new NotificacaoDAO(conn);
            List<Notificacao> notificacoes = notificacaoDAO.buscarNotificacaoPorUsuario(usuarioId);
        
            if(!notificacoes.isEmpty()){
                StringBuilder mensagem = new StringBuilder("Você tem as seguintes notificações:\n\n");

                for(Notificacao notif : notificacoes){
                    mensagem.append("- ").append(notif.getMensagem()).append("\n");
                }

                MensagemUtil.exibirAviso(mensagem.toString());

                notificacaoDAO.deletarNotificacoesPorUsuario(usuarioId);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao verificar notificações: " + e.getMessage());
            e.printStackTrace();
            MensagemUtil.exibirErro("Erro ao verificar notificações.");
        }
    }
}
