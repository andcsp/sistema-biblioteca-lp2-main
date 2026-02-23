
public class Livro extends ItemDoAcervo implements Reservavel, Validavel {
    private String autor;
    private String isbn;
    private boolean reservado;

    public Livro(String titulo, String autor, int ano, String isbn) {
        super(titulo, ano);
        setAutor(autor);
        this.isbn = isbn;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == "") {
            System.out.println("Erro: título inválido.");
        } else {
            this.autor = autor;
        }
    }

    @Override
    public int getPrazoEmprestimoDias() {
        return 14;
    }

    @Override
    public double getValorMultaPorDiaAtraso() {
        return 0.75;
    }

    @Override
    public String formatarParaEtiqueta() {
        return "ETIQUETA LIVRO - Título: " + getTitulo() + " | ISBN: " + isbn;
    }

    @Override
    public void reservar() {
        this.reservado = true;
    }

    @Override
    public void cancelarReserva() {
        this.reservado = false;
    }

    @Override
    public boolean isReservado() {
        return this.reservado;
    }

    @Override
    public boolean validar() {
        return getTitulo() != null && !getTitulo().isEmpty()
                && isbn != null && isbn.length() == 13;
    }

    @Override
    public String toString() {
        return "Livro '" + getTitulo() + "', de " + autor + " (" + getAno() + ") - Status: " + getStatus();
    }

}


