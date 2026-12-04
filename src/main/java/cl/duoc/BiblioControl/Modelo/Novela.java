package cl.duoc.BiblioControl.Modelo;

public class Novela extends Libro implements Calculable{

    public static final String TIPO = "Novela";
    private static final double COSTO_BASE = 15000;

    private String genero;
    private boolean edicionBolsillo;
    private boolean tieneIlustraciones;

    public Novela(String titulo, String autor, int cantidad, String genero, boolean edicionBolsillo, boolean tieneIlustraciones) {
        super(titulo, autor, cantidad);
        setGenero(genero);
        setEdicionBolsillo(edicionBolsillo);
        setTieneIlustraciones(tieneIlustraciones);
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        if(genero == null || genero.isBlank()) {
            throw new IllegalArgumentException("El genero no puede estar vacio.");
        }
        this.genero = genero;
    }

    public boolean isEdicionBolsillo() {
        return edicionBolsillo;
    }

    public void setEdicionBolsillo(boolean edicionBolsillo) {
        if(tieneIlustraciones && edicionBolsillo){
            throw new IllegalArgumentException("Una novela de bolsillo no puede tener ilustraciones.");
        }
        this.edicionBolsillo = edicionBolsillo;
    }

    public boolean isTieneIlustraciones() {
        return tieneIlustraciones;
    }

    public void setTieneIlustraciones(boolean tieneIlustraciones) {
        if(edicionBolsillo && tieneIlustraciones ){
            throw new IllegalArgumentException("Una novela con ilustraciones no puede ser de bolsillo.");
        }
        this.tieneIlustraciones = tieneIlustraciones;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calculoFinalPrecio() {
        double precioFinal = COSTO_BASE;
        if(edicionBolsillo) {
            precioFinal = COSTO_BASE * 0.90;
        }else if(tieneIlustraciones) {
            precioFinal = COSTO_BASE * 1.20;
        }
        return precioFinal;
    }
}
