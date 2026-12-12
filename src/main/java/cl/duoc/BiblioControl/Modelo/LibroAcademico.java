package cl.duoc.BiblioControl.Modelo;

public class LibroAcademico extends Libro{

    public static final String TIPO = "Libro Academico";
    public static final double COSTO_BASE = 20000;

    private String areaConocimiento;

    public LibroAcademico(String titulo, String autor, int cantidad, String areaConocimiento) {
        super(titulo, autor, cantidad);
        setAreaConocimiento(areaConocimiento);
    }

    public String getAreaConocimiento() {
        return areaConocimiento;
    }

    public void setAreaConocimiento(String areaConocimiento) {
        if (areaConocimiento == null || areaConocimiento.isBlank()) {
            throw new IllegalArgumentException("El libro debe tener un area de conocimiento.");
        }
        this.areaConocimiento = areaConocimiento.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getDetalle() {
        return getAreaConocimiento();
    }

    @Override
    public Double getPrecio() {
        return COSTO_BASE;
    }

}
