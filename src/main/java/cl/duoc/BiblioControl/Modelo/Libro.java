package cl.duoc.BiblioControl.Modelo;

public abstract class Libro  {

    private int id;
    private String titulo;
    private String autor;
    private int cantidad;

    protected Libro(String titulo, String autor, int cantidad) {
        setTitulo(titulo);
        setAutor(autor);
        setCantidad(cantidad);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El id del Libro no puede ser negativo.");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("El libro debe tener un titulo.");
        } else if (titulo.trim().length() > 100) {
            throw new IllegalArgumentException("El titulo no puede superar los 100 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("El libro debe tener un autor.");
        } else if (autor.trim().length() > 50) {
            throw new IllegalArgumentException("El nombre del autor no puede superar los 50 caracteres.");
        }
        this.autor = autor.trim();
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 0) {
            throw new IllegalArgumentException("El libro no puede tener stock negativo.");
        }
        this.cantidad = cantidad;
    }

    public abstract String getTipo();

    public abstract String getDetalle();

    public abstract Double getPrecio();

}

