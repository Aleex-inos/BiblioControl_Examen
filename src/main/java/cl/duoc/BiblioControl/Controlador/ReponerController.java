package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Dao.PersistenciaException;
import cl.duoc.BiblioControl.Modelo.Libro;
import cl.duoc.BiblioControl.Repository.LibroRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ReponerController {

    private final LibroRepository repository = new LibroRepository();

    @FXML private TextField txtStock;
    @FXML private Label lblStockActual;
    @FXML private Label lblMensaje;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelar;

    private Libro libro;

    @FXML
    private void onConfirmar() {
        String textoStock = txtStock.getText().trim();

        if (textoStock.isEmpty()) {
            mostrarError("Ingrese el nuevo stock.");
            return;
        }

        int nuevoStock;

        try {
            nuevoStock = Integer.parseInt(textoStock);
        } catch (NumberFormatException e) {
            mostrarError("Ingrese un numero valido.");
            return;
        }

        if (nuevoStock < 1) {
            mostrarError("El stock debe ser mayor a 0.");
            return;
        } else if (nuevoStock < libro.getCantidad()){
            mostrarError("El stock no puede ser inferior al actual.");
            return;
        }

        int stockAnterior = libro.getCantidad();

        try {
            libro.setCantidad(nuevoStock);
            repository.actualizar(libro);

            cerrarVentana();
        } catch (PersistenciaException | IllegalArgumentException e) {
            libro.setCantidad(stockAnterior);
            mostrarError("No fue posible actualizar el stock: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    public void cargarLibro(Libro libro) {
        this.libro = libro;

        lblStockActual.setText("Stock actual: " + libro.getCantidad());
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) txtStock.getScene().getWindow();
        escenario.close();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().remove("conexion-inactiva");

        if (! lblMensaje.getStyleClass().contains("conexion-activa")) {
            lblMensaje.getStyleClass().add("conexion-activa");
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().remove("conexion-activa");

        if (! lblMensaje.getStyleClass().contains("conexion-inactiva")) {
            lblMensaje.getStyleClass().add("conexion-inactiva");
        }
    }


}
