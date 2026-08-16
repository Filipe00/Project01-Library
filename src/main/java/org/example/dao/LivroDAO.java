package org.example.dao;

import org.example.connection.ConnectionFactory;
import org.example.model.Livro;

import java.sql.*;

public class LivroDAO {

    public LivroDAO() {
    }

    public void cadastrarLivro(Livro livro) {

        String sql = "INSERT INTO livros (titulo, autorId, disponivel) " +
                "VALUES (?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, livro.getTitulo());
            ps.setInt(2, livro.getAutorId());
            ps.setBoolean(3, livro.isDisponivel());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    livro.setId(rs.getInt(1));
                    System.out.println("Livro cadastrado no banco com sucesso.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar o livro.", e);
        }
    }

    public void removerLivro(int id) {

        String sqlRemoverEmprestimos = """
                DELETE FROM emprestimos
                WHERE livroId = ?;
                """;

        String sqlRemoverLivro = """
                DELETE FROM livros
                WHERE id = ?;
                """;

        Connection conn = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            //Remover empréstimos relacionados ao livro.
            try (PreparedStatement ps = conn.prepareStatement(sqlRemoverEmprestimos)) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }

            //Remover Livro.
            try (PreparedStatement ps = conn.prepareStatement(sqlRemoverLivro)) {

                ps.setInt(1, id);
                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.printf(
                            "Livro com id: %d removido com sucesso.%n",
                            id
                    );
                } else {
                    System.out.printf(
                            "Nenhum livro com id: %d foi encontrado.%n",
                            id
                    );
                }
            }

            conn.commit();

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            throw new RuntimeException(
                    "Erro ao remover livro e/ou associados.",
                    e
            );

        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}