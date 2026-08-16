package org.example.dao;

import org.example.connection.ConnectionFactory;
import org.example.model.Emprestimo;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    public EmprestimoDAO() {
    }

    public void cadastrarEmprestimo(Emprestimo emprestimo) {

        String sqlVerificarLivro =
                "SELECT disponivel " +
                        "FROM livros " +
                        "WHERE id = ?";

        String sqlEmprestimo =
                "INSERT INTO emprestimos " +
                        "(dataDoEmprestimo, usuarioId, livroId, dataDoVencimento, encerrado) " +
                        "VALUES (?, ?, ?, ?, ?)";

        String sqlAtualizarLivro =
                "UPDATE livros " +
                        "SET disponivel = false " +
                        "WHERE id = ?";

        Connection conn = null;

        try {
            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            // Verificar disponibilidade do livro.
            try (PreparedStatement psVerificarLivro = conn.prepareStatement(sqlVerificarLivro)) {

                psVerificarLivro.setInt(1, emprestimo.getLivroId());

                try (ResultSet rs = psVerificarLivro.executeQuery()){

                    if (!rs.next()) {
                        conn.rollback();
                        throw new RuntimeException("Livro não encontrado.");
                    }

                    boolean disponivel = rs.getBoolean("disponivel");

                    if (!disponivel) {
                        conn.rollback();
                        throw new RuntimeException("Este livro não encontra-se disponível");
                    }
                }
            }

            // Cadastrar empréstimo.
            try (PreparedStatement psEmp =
                         conn.prepareStatement(
                                 sqlEmprestimo,
                                 Statement.RETURN_GENERATED_KEYS)) {

                psEmp.setDate(
                        1,
                        Date.valueOf(
                                emprestimo.getDataDoEmprestimo()
                        )
                );

                psEmp.setInt(2, emprestimo.getUsuarioId());

                psEmp.setInt(3, emprestimo.getLivroId());

                psEmp.setDate(
                        4,
                        Date.valueOf(
                                emprestimo.getDataDoVencimento()
                        )
                );

                psEmp.setBoolean(
                        5,
                        emprestimo.isEncerrado()
                );

                int linhasAfetadas = psEmp.executeUpdate();

                if (linhasAfetadas == 0) {

                    conn.rollback();

                    throw new RuntimeException(
                            "Empréstimo não criado."
                    );
                }

                System.out.println(
                        "Empréstimo criado com sucesso."
                );

                try (ResultSet rs = psEmp.getGeneratedKeys()) {

                    if (rs.next()) {

                        emprestimo.setId(
                                rs.getInt(1)
                        );
                    }
                }
            }

            // Atualizar disponibilidade do livro.
            try (PreparedStatement psAtualizarLivro =
                         conn.prepareStatement(sqlAtualizarLivro)) {

                psAtualizarLivro.setInt(
                        1,
                        emprestimo.getLivroId()
                );

                int linhasAfetadas =
                        psAtualizarLivro.executeUpdate();

                if (linhasAfetadas == 0) {

                    conn.rollback();
                    throw new RuntimeException(
                            "Disponibilidade do livro não atualizada."
                    );
                }

                System.out.printf(
                        "\nO livro id:%d não está mais disponível\n",
                        emprestimo.getLivroId()
                );

                conn.commit();
            }

        } catch (SQLException e) {

            try {

                if (conn != null) {
                    conn.rollback();
                }

            } catch (SQLException ex) {
                System.out.println(ex.getMessage());
            }

            throw new RuntimeException(
                    "Erro ao cadastrar o empréstimo",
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



    public void encerrarEmprestimo(int id) {

        String sqlBuscarLivro =
                "SELECT livroId " +
                        "FROM emprestimos " +
                        "WHERE id = ?";


        String sqlAtualizarEmp =
                "UPDATE emprestimos " +
                        "SET encerrado = true " +
                        "WHERE id = ?";


        String sqlAtualizarLivro =
                "UPDATE livros " +
                        "SET disponivel = true " +
                        "WHERE id = ?";

        Connection conn = null;

        try {

            conn = ConnectionFactory.getConnection();
            conn.setAutoCommit(false);

            // Buscar id do livro relacionado.
            int livroId;

            try (PreparedStatement psBuscarLivro =
                         conn.prepareStatement(sqlBuscarLivro)) {

                psBuscarLivro.setInt(1, id);

                try (ResultSet rs =
                             psBuscarLivro.executeQuery()) {

                    if (!rs.next()) {

                        conn.rollback();
                        throw new RuntimeException(
                                "O id do livro relacionado ao empréstimo não foi encontrado"
                        );
                    }

                    livroId = rs.getInt("livroId");
                }
            }

            // Atualizar empréstimo.
            try (PreparedStatement psAtualizarEmp =
                         conn.prepareStatement(sqlAtualizarEmp)) {

                psAtualizarEmp.setInt(1, id);

                int linhasAfetadas =
                        psAtualizarEmp.executeUpdate();

                if (linhasAfetadas == 0) {

                    conn.rollback();
                    throw new RuntimeException(
                            "Empréstimo não atualizado."
                    );
                }

                System.out.println(
                        "Empréstimo encerrado com sucesso."
                );
            }

            // Atualizar disponibilidade do livro
            try (PreparedStatement psAtualizarLivro =
                         conn.prepareStatement(sqlAtualizarLivro)) {

                psAtualizarLivro.setInt(
                        1,
                        livroId
                );

                int linhasAfetadas =
                        psAtualizarLivro.executeUpdate();

                if (linhasAfetadas == 0) {

                    conn.rollback();

                    throw new RuntimeException(
                            "O livro não foi encontrado"
                    );
                }

                System.out.printf(
                        "\nO livro id:%d agora encontra-se disponível\n",
                        livroId
                );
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
                    "Erro ao encerrar empréstimo.",
                    e
            );

        } finally {

            try {

                if (conn != null) {
                    conn.close();
                }

            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public List<Emprestimo> listarAtrasados() {

        List<Emprestimo> emprestimoList =
                new ArrayList<>();

        String sql =
                "SELECT * " +
                        "FROM emprestimos " +
                        "WHERE dataDoVencimento < ? " +
                        "AND encerrado = false";

        try (Connection conn =
                     ConnectionFactory.getConnection();

             PreparedStatement ps =
                     conn.prepareStatement(sql)) {

            LocalDate hoje = LocalDate.now();

            ps.setDate(
                    1,
                    Date.valueOf(hoje)
            );

            try (ResultSet rs =
                         ps.executeQuery()) {


                while (rs.next()) {

                    int id =
                            rs.getInt("id");
                    LocalDate dataDoEmprestimo =
                            rs.getDate("dataDoEmprestimo")
                                    .toLocalDate();
                    int usuarioId =
                            rs.getInt("usuarioId");
                    int livroId =
                            rs.getInt("livroId");
                    LocalDate dataDoVencimento =
                            rs.getDate("dataDoVencimento")
                                    .toLocalDate();
                    boolean encerrado =
                            rs.getBoolean("encerrado");

                    emprestimoList.add(
                            new Emprestimo(
                                    id,
                                    dataDoEmprestimo,
                                    usuarioId,
                                    livroId,
                                    dataDoVencimento,
                                    encerrado
                            )
                    );
                }

                return emprestimoList;
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}