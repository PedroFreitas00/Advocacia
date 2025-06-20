package DAO;

import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.ListaHistoricoProcesso;
import model.ListaProcessoAdvogado;
import model.ListaProcessoCliente;
import model.Processo;
import model.Enums.Especializacao;
import model.Enums.Status;

public class ProcessoDAO {

    private Connection conexao;

    public ProcessoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public int inserirProcesso(Processo processo) throws SQLException {
        String sql = "INSERT INTO processos (cliente_id, advogado_id, nome_cliente_historico, nome_advogado_historico, status, descricao, data_solicitacao, data_encerramento) VALUES (?, ?, ?, ?, ?::processo_status_tipo, ?, ?, ?)";
        int idGerado = -1;

        try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (processo.getClienteId() != null) {
                pstmt.setInt(1, processo.getClienteId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }

            if (processo.getAdvogadoId() != null) {
                pstmt.setInt(2, processo.getAdvogadoId());
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }

            pstmt.setString(3, processo.getNomeClienteHistorico());
            pstmt.setString(4, processo.getNomeAdvogadoHistorico());
            pstmt.setString(5, processo.getStatus().name());
            pstmt.setString(6, processo.getDescricao());

            pstmt.setDate(7,
                    processo.getDataSolicitacao() != null ? Date.valueOf(processo.getDataSolicitacao()) : null);
            pstmt.setDate(8,
                    processo.getDataEncerramento() != null ? Date.valueOf(processo.getDataEncerramento()) : null);

            int linhaAfetadas = pstmt.executeUpdate();

            if (linhaAfetadas > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGerado = rs.getInt(1);
                    }
                }
            } else {
                throw new SQLException("Falha ao inserir processo, nenhuma linha afetada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inserir processo: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        return idGerado;
    }

    // Lista os processos que estão com status 'Solicitado' e disponíveis para o advogado aceitar
    public List<ListaProcessoAdvogado> listarPedidosProcessos(Integer idAdvogadoLogado, Integer idFiltro,
            String nomeClienteFiltro, LocalDate dataSolicitacaoFiltro) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT p.id, p.cliente_id, p.nome_cliente_historico, p.status, p.descricao, p.data_solicitacao " +
                        "FROM processos p " +
                        "LEFT JOIN processos_advogados_rejeitados par ON p.id = par.processo_id AND par.advogado_id = ? "
                        +
                        "WHERE p.status = 'Solicitado' AND p.advogado_id IS NULL " +
                        "AND par.processo_id IS NULL");

        List<Object> parametros = new ArrayList<>();
        parametros.add(idAdvogadoLogado);

        if (idFiltro != null && idFiltro > 0) {
            sqlBuilder.append(" AND p.id = ?");
            parametros.add(idFiltro);
        }

        if (nomeClienteFiltro != null && !nomeClienteFiltro.trim().isEmpty()) {
            sqlBuilder.append(" AND p.nome_cliente_historico ILIKE ?");
            parametros.add("%" + nomeClienteFiltro.trim() + "%");
        }

        if (dataSolicitacaoFiltro != null) {
            sqlBuilder.append(" AND p.data_solicitacao = ?");
            parametros.add(Date.valueOf(dataSolicitacaoFiltro));
        }

        sqlBuilder.append(" ORDER BY p.data_solicitacao ASC");

        List<ListaProcessoAdvogado> pedidos = new ArrayList<>();

        try (PreparedStatement pstmt = conexao.prepareStatement(sqlBuilder.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                pstmt.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(new ListaProcessoAdvogado(
                            rs.getInt("id"),
                            rs.getString("nome_cliente_historico"),
                            rs.getString("status"),
                            rs.getString("descricao"),
                            rs.getDate("data_solicitacao").toLocalDate()));
                }
            }
            return pedidos;
        }
    }

    // Marca que um advogado rejeitou um processo (não aparecerá mais na lista para ele)
    public boolean rejeitarProcessoAdvogado(int processo_id, int advogado_id) throws SQLException {
        String sql = "INSERT INTO processos_advogados_rejeitados (processo_id, advogado_id) VALUES (?, ?) ON CONFLICT (processo_id, advogado_id) DO NOTHING";
        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, processo_id);
            pstmt.setInt(2, advogado_id);
            int linhaAfetadas = pstmt.executeUpdate();
            return linhaAfetadas > 0;
        } catch (SQLException e) {
            System.out.println("Erro ao registrar rejeição de processos para advogado: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // Lista os processos que o advogado aceitou e estão com status 'Pendente'
    public List<ListaProcessoAdvogado> listaProcessosAceito(Integer idAvogadoLogado, Integer idFiltro,
            String nomeClienteFiltro, LocalDate dataSolicitacaoFiltro) throws SQLException {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT id, cliente_id, nome_cliente_historico, status, descricao, data_solicitacao, data_encerramento ")
                .append("FROM processos ")
                .append("WHERE advogado_id = ?::integer ");

        List<String> condicoes = new ArrayList<>();
        List<Object> parametros = new ArrayList<>();

        parametros.add(idAvogadoLogado);

        condicoes.add("status = 'Pendente'");

        if (idFiltro != null && idFiltro > 0) {
            condicoes.add("id = ?");
            parametros.add(idFiltro);
        }

        if (nomeClienteFiltro != null && !nomeClienteFiltro.trim().isEmpty()) {
            condicoes.add("nome_cliente_historico ILIKE ?");
            parametros.add("%" + nomeClienteFiltro.trim() + "%");
        }

        if (dataSolicitacaoFiltro != null) {
            condicoes.add("data_solicitacao = ?");
            parametros.add(Date.valueOf(dataSolicitacaoFiltro));
        }

        if (!condicoes.isEmpty()) {
            sqlBuilder.append(" AND ").append(String.join(" AND ", condicoes));
        }

        sqlBuilder.append(" ORDER BY data_solicitacao DESC");

        List<ListaProcessoAdvogado> processos = new ArrayList<>();
        ResultSet rs = null;

        try (PreparedStatement pstmt = conexao.prepareStatement(sqlBuilder.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                pstmt.setObject(i + 1, parametros.get(i));
            }

            rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nomeCliente = rs.getString("nome_cliente_historico");
                String status = rs.getString("status");
                String descricao = rs.getString("descricao");
                LocalDate dataSolicitacao = rs.getDate("data_solicitacao").toLocalDate();

                ListaProcessoAdvogado processo = new ListaProcessoAdvogado(id, nomeCliente, status, descricao,
                        dataSolicitacao);
                processos.add(processo);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar processos: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Erro ao fechar ResultSet: " + e.getMessage());
                }
            }
        }
        return processos;
    }

    // Lista os processos de um cliente, com filtros por ID, advogado, status e datas
    public List<ListaProcessoCliente> listarProcessosCliente(
            Integer idCliente,
            Integer idFiltro,
            String nomeAdvogadoFiltro,
            Status statusFiltro,
            LocalDate dataSolicitacaoFiltro) throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT p.id, u.nome AS nome_advogado, a.especializacao, p.descricao, p.status, p.data_solicitacao " +
                        "FROM processos p " +
                        "LEFT JOIN advogados a ON p.advogado_id = a.id " +
                        "LEFT JOIN usuarios u ON a.id = u.id " +
                        "WHERE p.cliente_id = ?");

        List<Object> parametros = new ArrayList<>();
        parametros.add(idCliente);

        if (idFiltro != null && idFiltro > 0) {
            sql.append(" AND p.id = ?");
            parametros.add(idFiltro);
        }

        if (nomeAdvogadoFiltro != null && !nomeAdvogadoFiltro.trim().isEmpty()) {
            sql.append(" AND u.nome ILIKE ?");
            parametros.add("%" + nomeAdvogadoFiltro.trim() + "%");
        }

        if (statusFiltro != null) {
            sql.append(" AND p.status = ?");
            parametros.add(statusFiltro.name());
        }

        if (dataSolicitacaoFiltro != null) {
            sql.append(" AND p.data_solicitacao = ?");
            parametros.add(Date.valueOf(dataSolicitacaoFiltro));
        }

        sql.append(" ORDER BY p.data_solicitacao DESC");

        List<ListaProcessoCliente> processos = new ArrayList<>();

        try (PreparedStatement pstmt = conexao.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                pstmt.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    processos.add(new ListaProcessoCliente(
                            rs.getInt("id"),
                            rs.getString("nome_advogado"),
                            rs.getString("especializacao") != null
                                    ? Especializacao.valueOf(rs.getString("especializacao"))
                                    : null,
                            rs.getString("descricao"),
                            Status.valueOf(rs.getString("status")),
                            rs.getDate("data_solicitacao").toLocalDate()));
                }
            }
        }
        return processos;
    }

    // Lista todos os processos do sistema (histórico completo), com filtros
    public List<ListaHistoricoProcesso> listarHistoricoProcesso(Integer idFiltro, String nomeAdvogado, String nomeCliente, String status, LocalDate dataSolicitacao, LocalDate dataEncerramento) throws SQLException{
        List<ListaHistoricoProcesso> lista = new ArrayList<>();

        String sql = "SELECT p.id, uc.nome AS nome_cliente, ua.nome AS nome_advogado, p.descricao, p.status, p.data_solicitacao, p.data_encerramento " +
                    "FROM processos p " +
                    "LEFT JOIN clientes c ON p.cliente_id = c.id " +
                    "LEFT JOIN usuarios uc ON c.id = uc.id " +
                    "LEFT JOIN advogados a ON p.advogado_id = a.id " +
                    "LEFT JOIN usuarios ua ON a.id = ua.id " +
                    "WHERE 1=1";
                
        List<Object> parametros = new ArrayList<>();

        if(idFiltro != null){
            sql += " AND p.id = ?";
            parametros.add(idFiltro);
        }

        if(nomeAdvogado != null && !nomeAdvogado.trim().isEmpty()){
            sql += " AND ua.nome ILIKE ?";
            parametros.add("%" + nomeAdvogado.trim() + "%");
        }

        if(nomeCliente != null && !nomeCliente.trim().isEmpty()){
            sql += " AND uc.nome ILIKE ?";
            parametros.add("%" + nomeCliente.trim() + "%");
        }

        if(status != null && !status.trim().isEmpty()){
            sql += " AND p.status ILIKE ?";
            parametros.add(status.trim());
        }

        if(dataSolicitacao != null){
            sql += " AND p.data_solicitacao = ?";
            parametros.add(Date.valueOf(dataSolicitacao));
        }

        if(dataEncerramento != null){
            sql += " AND p.data_encerramento = ?";
            parametros.add(Date.valueOf(dataEncerramento));
        }

        try(PreparedStatement pstmt = conexao.prepareStatement(sql)){
            for (int i = 0; i < parametros.size(); i++){
                pstmt.setObject(i + 1, parametros.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                lista.add(new ListaHistoricoProcesso(
                    rs.getInt("id"),
                    rs.getString("nome_cliente"),
                    rs.getString("nome_advogado"),
                    rs.getString("descricao"),
                    rs.getString("status"),
                    rs.getDate("data_solicitacao") != null ? rs.getDate("data_solicitacao").toLocalDate() : null,
                    rs.getDate("data_encerramento") != null ? rs.getDate("data_encerramento").toLocalDate() : null) 
                    );
            }
        }
        return lista;
    }



    public Processo buscarProcessoPorId(int id) throws SQLException {
        String sql = "SELECT id, cliente_id, advogado_id, nome_cliente_historico, nome_advogado_historico, status, descricao, data_solicitacao, data_encerramento "
                +
                "FROM processos WHERE id = ?";

        Processo processo = null;
        ResultSet rs = null;

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                int processoId = rs.getInt("id");
                Integer clienteId = rs.getObject("cliente_id", Integer.class);
                Integer advogadoId = rs.getObject("advogado_id", Integer.class);
                String nomeClienteHistorico = rs.getString("nome_cliente_historico");
                String nomeAdvogadoHistorico = rs.getString("nome_advogado_historico");
                Status status = Status.valueOf(rs.getString("status"));
                String descricao = rs.getString("descricao");
                LocalDate dataSolicitacao = rs.getDate("data_solicitacao").toLocalDate();
                LocalDate dataEncerramento = rs.getDate("data_encerramento") != null
                        ? rs.getDate("data_encerramento").toLocalDate()
                        : null;

                processo = new Processo(processoId, clienteId, advogadoId, nomeClienteHistorico, nomeAdvogadoHistorico,
                        status, descricao, dataSolicitacao, dataEncerramento);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar processo por ID: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Erro ao fechar ResultSet: " + e.getMessage());
                }
            }
        }
        return processo;
    }

    public boolean atualizarProcesso(Processo processo) throws SQLException {
        String sql = "UPDATE processos SET cliente_id = ?, advogado_id = ?, nome_cliente_historico = ?, nome_advogado_historico = ?, status = ?::processo_status_tipo, descricao = ?, data_solicitacao = ?, data_encerramento = ? WHERE id = ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            if (processo.getClienteId() != null) {
                pstmt.setInt(1, processo.getClienteId());
            } else {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            }

            if (processo.getAdvogadoId() != null) {
                pstmt.setInt(2, processo.getAdvogadoId());
            } else {
                pstmt.setNull(2, java.sql.Types.INTEGER);
            }

            pstmt.setString(3, processo.getNomeClienteHistorico());
            pstmt.setString(4, processo.getNomeAdvogadoHistorico());
            pstmt.setString(5, processo.getStatus().name());
            pstmt.setString(6, processo.getDescricao());

            pstmt.setDate(7,
                    processo.getDataSolicitacao() != null ? Date.valueOf(processo.getDataSolicitacao()) : null);
            pstmt.setDate(8,
                    processo.getDataEncerramento() != null ? Date.valueOf(processo.getDataEncerramento()) : null);
            pstmt.setInt(9, processo.getId());

            int linhaAfetadas = pstmt.executeUpdate();
            return linhaAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar processo: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
