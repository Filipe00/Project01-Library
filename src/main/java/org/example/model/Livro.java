package org.example.model;

public class Livro {

    private int id;
    private String titulo;
    private int autorId;
    private boolean disponivel;

    public Livro() {
    }

    public Livro(String titulo, int autorId) {
        this.titulo = titulo;
        this.autorId = autorId;
        disponivel = true;
    }

    public Livro(int id, String titulo, int autorId, boolean disponivel) {
        this.id = id;
        this.titulo = titulo;
        this.autorId = autorId;
        this.disponivel = disponivel;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getAutorId() {
        return autorId;
    }

    public void setAutorId(int autorId) {
        this.autorId = autorId;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }

    @Override
    public String toString() {
        return "Livro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", autorId=" + autorId +
                ", disponivel=" + disponivel +
                '}';
    }
}