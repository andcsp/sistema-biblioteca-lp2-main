public class DVD extends ItemDoAcervo implements Reservavel{
    private int duracaoMinutos;

    public DVD(String titulo, int ano, int duracaoMinutos){
        super(titulo, ano);
        this.duracaoMinutos = duracaoMinutos;
    }


    @Override
    public int getPrazoEmprestimoDias(){
        return 3;
    }

    @Override
    public double getValorMultaPorDiaAtraso() {
        return 2.00;
    }

    @Override
    public void reservar() {

    }

    @Override
    public void cancelarReserva() {

    }

    @Override
    public boolean isReservado() {
        return false;
    }

    @Override
    public String toString() {
        return String.format("DVD '%s', de (%d) - %d min - Status: %s",
                getTitulo(), getAno(), duracaoMinutos, getStatus());
    }

    @Override
    public String formatarParaEtiqueta() {
        return "ETIQUETA DVD - Título: " + getTitulo();
    }


}
