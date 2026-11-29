package c;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PeixeDAO {
    public void atualizar(Peixe peixe) throws SQLException {
        String sql = "UPDATE peixes SET especie = ?, preco = ?, estoque = ? WHERE id = ?";
        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, peixe.getEspecie());
            comando.setBigDecimal(2, java.math.BigDecimal.valueOf(peixe.getPreco()));
            comando.setInt(3, peixe.getEstoque());
            comando.setInt(4, peixe.getId());
            if (comando.executeUpdate() != 1) {
                throw new SQLException("O peixe não foi encontrado. Atualize a lista.");
            }
        }
    }

    public void excluir(int id) throws SQLException {
        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement("DELETE FROM peixes WHERE id = ?")) {
            comando.setInt(1, id);
            if (comando.executeUpdate() != 1) {
                throw new SQLException("O peixe não foi encontrado. Atualize a lista.");
            }
        }
    }

    public void inserir(Peixe peixe) throws SQLException {
        String sql = "INSERT INTO peixes (especie, preco, estoque) VALUES (?, ?, ?)";
        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            comando.setString(1, peixe.getEspecie());
            comando.setBigDecimal(2, java.math.BigDecimal.valueOf(peixe.getPreco()));
            comando.setInt(3, peixe.getEstoque());
            comando.executeUpdate();
            try (ResultSet chaves = comando.getGeneratedKeys()) {
                if (chaves.next()) {
                    peixe.setId(chaves.getInt(1));
                }
            }
        }
    }

    public List<Peixe> listar() throws SQLException {
        List<Peixe> peixes = new ArrayList<>();
        try (Connection conexao = ConexaoDB.conectar();
             PreparedStatement comando = conexao.prepareStatement("SELECT id, especie, preco, estoque FROM peixes ORDER BY id");
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                Peixe peixe = new Peixe(resultado.getString("especie"),
                    resultado.getDouble("preco"), resultado.getInt("estoque"));
                peixe.setId(resultado.getInt("id"));
                peixes.add(peixe);
            }
        }
        return peixes;
    }
}
