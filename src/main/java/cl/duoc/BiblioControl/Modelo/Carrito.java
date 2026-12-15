package cl.duoc.BiblioControl.Modelo;

public class Carrito {

    private Libro libro;
    private int cantidad;

    public Carrito(Libro libro, int cantidad) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo.");
        }
        this.libro = libro;
        setCantidad(cantidad);
    }

    public Libro getLibro() {
        return libro;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
        }
        this.cantidad = cantidad;
    }
    public String getTitulo() {
        return libro.getTitulo();
    }

    public Double getSubtotal(boolean tieneCredencial) {

        double precio = libro.getPrecio();

        if(tieneCredencial && libro instanceof LibroAcademico) {
            precio = precio * 0.90;
        }
        return precio * cantidad;
    }

}
