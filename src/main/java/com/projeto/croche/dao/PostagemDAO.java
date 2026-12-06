package com.projeto.croche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.projeto.croche.database_manager.DatabaseManager;
import com.projeto.croche.model.Postagem;

public class PostagemDAO {

    // Instância única da classe PostagemDAO, método getInstance() retorna a
    // instância única da classe, garantindo que apenas uma instância seja criada
    // durante a execução do programa. Isso é útil para gerenciar o acesso aos dados
    // das postagens de forma centralizada e consistente.
    private static class Holder {
        private static final PostagemDAO INSTANCE = new PostagemDAO();
    }

    private PostagemDAO() {
    }

    public static PostagemDAO getInstance() {
        return Holder.INSTANCE;
    }

    // Métodos para acessar e manipular os dados das postagens no banco de dados
    public void salvarPostagem(Long usuarioId, String imagemURL, String legenda) {

        try (Connection connection = DatabaseManager.conectar();
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO postagens (usuario_id, imagem_url, legenda) VALUES (?, ?, ?)")) {
            statement.setLong(1, usuarioId);
            statement.setString(2, imagemURL);
            statement.setString(3, legenda);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar postagem", e);
        }

        // Lógica para salvar a postagem no banco de dados
        System.out.println("Salvando postagem: " + legenda + ", Autor: " + usuarioId);
    }

    public void salvarPostagem(Postagem postagem) {
        if (postagem.getAutor().getId() == null) {
            throw new IllegalArgumentException("O autor da postagem precisa estar autenticado");
        }
        salvarPostagem(
                postagem.getAutor().getId(),
                postagem.getImagemUrl(),
                postagem.getLegenda());
    }
    public void listarPostagens() {
        // Lógica para listar as postagens do banco de dados
        System.out.println("Listando postagens...");

        try (Connection connection = DatabaseManager.conectar();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT p.id, p.imagem_url, p.legenda, u.nome AS autor_nome " +
                                "FROM postagens p " +
                                "JOIN usuarios u ON p.usuario_id = u.id")) {

            var resultSet = statement.executeQuery();
            while (resultSet.next()) {
                Long id = resultSet.getLong("id");
                String imagemUrl = resultSet.getString("imagem_url");
                String legenda = resultSet.getString("legenda");
                String autorNome = resultSet.getString("autor_nome");

                System.out.println("Postagem ID: " + id);
                System.out.println("Imagem URL: " + imagemUrl);
                System.out.println("Legenda: " + legenda);
                System.out.println("Autor: " + autorNome);
                System.out.println("---------------------------");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar postagens", e);
        }
    }
}
