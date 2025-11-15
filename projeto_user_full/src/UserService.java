package login;

import java.sql.*;

/**
 * Classe responsável por validar usuário no banco de dados.
 * Correções aplicadas:
 * - Uso de PreparedStatement para evitar SQL injection
 * - Driver MySQL correto
 * - try-with-resources para fechar recursos automaticamente
 * - mensagens de erro no catch
 */
public class UserService {

    /**
     * Realiza a conexão com o banco de dados.
     * Em produção, credenciais não devem ficar hardcoded.
     */
    private Connection conectarBD() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://127.0.0.1/test?user=lopes&password=123";
            return DriverManager.getConnection(url);

        } catch (Exception e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
            return null;
        }
    }

    /**
     * Verifica se o usuário existe no banco de dados.
     * @param login nome de login
     * @param senha senha do usuário
     * @return true se usuário autenticado, false caso contrário
     */
    public boolean verificarUsuario(String login, String senha) {

        final String query = "SELECT nome FROM usuarios WHERE login = ? AND senha = ?";

        // validação de parâmetros
        if (login == null || senha == null) {
            System.out.println("Parâmetros inválidos"); 
            return false;
        }

        try (Connection conn = conectarBD()) {
            if (conn == null) {
                System.out.println("Não foi possível conectar ao banco de dados");
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, login);
                ps.setString(2, senha);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        // opcional: recuperar nome se necessário
                        String nome = rs.getString("nome");
                        return true;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Erro ao verificar usuário: " + e.getMessage());
        }

        return false;
    }
}
