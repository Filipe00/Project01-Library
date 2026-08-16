package org.example.model;

import java.time.LocalDate;

public class Emprestimo {

    private int id;
    private LocalDate dataDoEmprestimo;
    private int usuarioId;
    private int livroId;
    private LocalDate dataDoVencimento;
    private boolean encerrado;

    public Emprestimo() {
    }

    public Emprestimo(LocalDate dataDoEmprestimo, int usuarioId,
                      int livroId, LocalDate dataDoVencimento) {

        this.dataDoEmprestimo = dataDoEmprestimo;
        this.usuarioId = usuarioId;
        this.livroId = livroId;
        this.dataDoVencimento = dataDoVencimento;
        encerrado = false;
    }

    public Emprestimo(int id, LocalDate dataDoEmprestimo,
                      int usuarioId, int livroId,
                      LocalDate dataDoVencimento,
                      boolean encerrado) {

        this.id = id;
        this.dataDoEmprestimo = dataDoEmprestimo;
        this.usuarioId = usuarioId;
        this.livroId = livroId;
        this.dataDoVencimento = dataDoVencimento;
        this.encerrado = encerrado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDataDoEmprestimo() {
        return dataDoEmprestimo;
    }

    public void setDataDoEmprestimo(LocalDate dataDoEmprestimo) {
        this.dataDoEmprestimo = dataDoEmprestimo;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public int getLivroId() {
        return livroId;
    }

    public void setLivroId(int livroId) {
        this.livroId = livroId;
    }

    public LocalDate getDataDoVencimento() {
        return dataDoVencimento;
    }

    public void setDataDoVencimento(LocalDate dataDoVencimento) {
        this.dataDoVencimento = dataDoVencimento;
    }

    public boolean isEncerrado() {
        return encerrado;
    }

    public void setEncerrado(boolean encerrado) {
        this.encerrado = encerrado;
    }

    @Override
    public String toString() {
        return "Emprestimo{" +
                "id=" + id +
                ", dataDoEmprestimo=" + dataDoEmprestimo +
                ", usuarioId=" + usuarioId +
                ", livroId=" + livroId +
                ", dataDoVencimento=" + dataDoVencimento +
                ", encerrado=" + encerrado +
                '}';
    }
}