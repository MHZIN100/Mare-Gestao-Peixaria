package c;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoDB {
    private static final String URL = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://127.0.0.1:3306/peixaria?connectTimeout=5000&socketTimeout=5000");
    private static final String USUARIO = System.getenv().getOrDefault("DB_USER", "root");
    private static final String SENHA = System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }

    public static void main(String[] args) throws SQLException {
        try (Connection conexao = conectar();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(
                 "SELECT DATABASE() AS banco, COUNT(*) AS total FROM peixes")) {
            if (resultado.next()) {
                System.out.printf("Conexão estabelecida com sucesso! Banco: %s | Peixes cadastrados: %d%n",
                    resultado.getString("banco"), resultado.getInt("total"));
            }
        }
    }
}
