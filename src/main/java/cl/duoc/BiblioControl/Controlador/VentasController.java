package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Dao.PersistenciaException;
import cl.duoc.BiblioControl.Modelo.Carrito;
import cl.duoc.BiblioControl.Modelo.Libro;
import cl.duoc.BiblioControl.Repository.LibroRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class VentasController {

    private final LibroRepository repository = new LibroRepository();

    @FXML private TextField txtBuscarLibro;
    @FXML private TableView<Libro> tablaLibrosDisponibles;
    @FXML private TableColumn<Libro, String> colTituloDisponible;
    @FXML private TableColumn<Libro, Integer> colStockDisponible;
    @FXML private TableColumn<Libro, Double> colPrecioUnitario;
    @FXML private TableView<Carrito> tablaCarrito;
    @FXML private TableColumn<Carrito, String> colTituloCarrito;
    @FXML private TableColumn<Carrito, Integer> colCantidadCarrito;
    @FXML private TableColumn<Carrito, Double> colSubtotalCarrito;
    @FXML private Button btnAgregarCarrito;
    @FXML private Button btnAumentarCantidad;
    @FXML private Button btnDisminuirCantidad;
    @FXML private Button btnCancelarVenta;
    @FXML private Button btnConfirmarVenta;
    @FXML private CheckBox chkCredencialEstudiante;
    @FXML private Label lblTotalVenta;
    @FXML private Label lblMensaje;

    private ObservableList<Libro> listaLibrosDisponibles;
    private ObservableList<Carrito> listaCarrito;

    @FXML
    private void initialize() {

        listaLibrosDisponibles = FXCollections.observableArrayList();
        listaCarrito = FXCollections.observableArrayList();

        tablaLibrosDisponibles.setItems(listaLibrosDisponibles);
        tablaCarrito.setItems(listaCarrito);

        colTituloDisponible.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colStockDisponible.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colPrecioUnitario.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecio()));

        colTituloCarrito.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCantidadCarrito.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colSubtotalCarrito.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSubtotal()));

        txtBuscarLibro.textProperty().addListener((obs, anterior, nuevo) -> filtrarLibros());

        cargarLibros();
    }

    private void cargarLibros() {
        try {
            listaLibrosDisponibles.clear();

            listaLibrosDisponibles.addAll(repository.obtenerTodos());
            filtrarLibros();
        } catch (PersistenciaException e) {
            mostrarError("No fue posible cargar los libros " + e.getMessage());
        }
    }

    private void filtrarLibros() {
        if (listaLibrosDisponibles == null) {
            return;
        }

        String texto = txtBuscarLibro.getText().toLowerCase();

        ObservableList<Libro> resultados = FXCollections.observableArrayList();

        for (Libro libro : listaLibrosDisponibles) {
            boolean coincideTexto =
                    libro.getTitulo().toLowerCase().contains(texto) ||
                            libro.getAutor().toLowerCase().contains(texto) ||
                            String.valueOf(libro.getId()).contains(texto);


            if (coincideTexto) {
                resultados.add(libro);
            }
        }
        tablaLibrosDisponibles.setItems(resultados);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje("Error : " + mensaje);
    }

}
