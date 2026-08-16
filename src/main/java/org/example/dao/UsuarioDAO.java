package org.example.dao;

import org.example.connection.ConnectionFactory;
import org.example.model.Usuario;

import java.sql.*;

public class UsuarioDAO {

    public UsuarioDAO() {
    }

    public void cadastrarUsuario(Usuario usuario) {

        String sql = "INSERT INTO usuarios (nome, dataCadastro) " +
                "VALUES (?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();

             PreparedStatement ps = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS)) {


            ps.setString(1, usuario.getNome());
            ps.setDate(2, Date.valueOf(usuario.getDataCadastro()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    usuario.setId(rs.getInt(1));

                    System.out.println("Usuario cadastrado no banco com sucesso.");
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException("Erro ao cadastrar o usuário.", e);
        }
    }
}