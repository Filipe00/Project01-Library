package org.example.dao;


import org.example.connection.ConnectionFactory;
import org.example.model.Autor;

import java.sql.*;

public class AutorDAO {

    public AutorDAO() {
    }

    public void cadastrarAutor(Autor autor) {

        String sql = "INSERT INTO autores (nome) " +
                "VALUES (?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, autor.getNome());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    autor.setId(rs.getInt(1));
                    System.out.println("Autor cadastrado no banco com sucesso.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar o autor.", e);
        }
    }
}