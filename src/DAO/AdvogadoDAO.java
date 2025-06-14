package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Advogado;
import model.AdvogadoListagem;

public class AdvogadoDAO {

    private Connection conexao;

    public AdvogadoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public boolean inserirAdvogado(Advogado advogado) throws SQLException {
        String sql = "INSERT INTO advogados (id, especializacao) VALUES (?, ?::especializacao_tipo)";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setInt(1, advogado.getId());
            pstmt.setString(2, advogado.getEsp().name());

            int linhasAfetadas = pstmt.executeUpdate();

            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("Erro ao inserir advogado: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    public List<AdvogadoListagem> listarAdvogados(String nomeFiltro, String especializacaoFiltro) throws SQLException {
        StringBuilder sqBuilder = new StringBuilder("Select u.id, u.nome, a.especializacao ")
                .append("FROM usuarios u ")
                .append("JOIN advogados a ON u.id = a.id ")
                .append("WHERE u.tipo = 'advogado'");

        List<String> condicoes = new ArrayList<>();
        List<Object> parametros = new ArrayList<>();

        if (nomeFiltro != null && !nomeFiltro.trim().isEmpty()) {
            condicoes.add("u.nome ILIKE ?");
            parametros.add("%" + nomeFiltro.trim() + "%");
        }

        if (especializacaoFiltro != null && !especializacaoFiltro.trim().isEmpty()) {
            condicoes.add("a.especializacao = ?::especializacao_tipo");
            parametros.add(especializacaoFiltro.trim());
        }

        if (!condicoes.isEmpty()) {
            sqBuilder.append(" AND ").append(String.join(" AND ", condicoes));
        }

        List<AdvogadoListagem> advogadosListagem = new ArrayList<>();
        ResultSet rs = null;

        try (PreparedStatement pstmt = conexao.prepareStatement(sqBuilder.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                pstmt.setObject(i + 1, parametros.get(i));
            }

            rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String nome = rs.getString("nome");
                String especializacaoStr = rs.getString("especializacao");

                AdvogadoListagem advogado = new AdvogadoListagem(id, nome, especializacaoStr);
                advogadosListagem.add(advogado);
            }
        } catch (SQLException e) {
            System.err.println("Erro ao listar advogados: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.err.println("Erro ao fechar ResultSet: " + e.getMessage());
                }
            }
        }
        return advogadosListagem;
    }

    public List<AdvogadoListagem> listarTodosAdvogado() throws SQLException{
        return listarAdvogados(null, null);
    }
}
