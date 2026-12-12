package cl.duoc.BiblioControl.Modelo;

public class Comic extends Libro implements Calculable{

    public static final String TIPO = "Comic";
    private static final double COSTO_BASE = 12000;

    private boolean esColeccionable;
    private boolean estaDescatalogado;

    public Comic(String titulo, String autor, int cantidad, boolean esColeccionable, boolean estaDescatalogado) {
        super(titulo, autor, cantidad);
        this.esColeccionable = esColeccionable;
        this.estaDescatalogado = estaDescatalogado;
    }

    public boolean isEsColeccionable() {
        return esColeccionable;
    }

    public void setEsColeccionable(boolean esColeccionable) {
        this.esColeccionable = esColeccionable;
    }

    public boolean isEstaDescatalogado() {
        return estaDescatalogado;
    }

    public void setEstaDescatalogado(boolean estaDescatalogado) {
        this.estaDescatalogado = estaDescatalogado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        String coleccionable;
        String descatalogado;

        if (isEsColeccionable()){
            coleccionable = "Es coleccionable : Si";
        }else{
            coleccionable = "Es coleccionable : No";
        }

        if (isEstaDescatalogado()){
            descatalogado = "Esta descatalogado : Si";
        }else{
            descatalogado = "Esta descatalogado : No";
        }

        return coleccionable + "|" + descatalogado;
    }

    @Override
    public Double getPrecio() {
        return calculoFinalPrecio();
    }

    @Override
    public double calculoFinalPrecio() {
        double precioFinal = COSTO_BASE;
        if(esColeccionable){
            precioFinal = COSTO_BASE * 1.20;
        }
        return precioFinal;
    }
}
