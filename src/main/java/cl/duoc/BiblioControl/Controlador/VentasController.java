package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Dao.PersistenciaException;
import cl.duoc.BiblioControl.Modelo.Carrito;
import cl.duoc.BiblioControl.Modelo.Libro;
import cl.duoc.BiblioControl.Modelo.LibroAcademico;
import cl.duoc.BiblioControl.Repository.LibroRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
        colPrecioUnitario.setCellFactory(col -> new TableCell<Libro, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null :
                        "$" + String.format(Locale.GERMANY, "%,.0f", precio));
            }
        });
        colTituloCarrito.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colCantidadCarrito.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colSubtotalCarrito.setCellFactory(col -> new TableCell<Carrito, Double>() {
            @Override
            protected void updateItem(Double precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null :
                        "$" + String.format(Locale.GERMANY, "%,.0f", precio));
            }
        });
        colSubtotalCarrito.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSubtotal(chkCredencialEstudiante.isSelected())));

        txtBuscarLibro.textProperty().addListener((obs, anterior, nuevo) -> filtrarLibros());
        chkCredencialEstudiante.selectedProperty().addListener((obs, anterior, nuevo) -> {actualizarTotal(); tablaCarrito.refresh();
        });

        cargarLibros();
        actualizarTotal();
    }

    @FXML
    private void onAgregarCarrito() {
        Libro seleccionado = tablaLibrosDisponibles.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Debe seleccionar un libro.");
            return;
        }
        if (seleccionado.getCantidad() == 0) {
            mostrarError("El libro seleccionado no tiene stock disponible.");
            return;
        }

        Carrito itemEncontrado = null;

        for (Carrito item : listaCarrito) {
            if (item.getLibro().getId() == seleccionado.getId()) {
                itemEncontrado = item;
                break;
            }
        }

        if (itemEncontrado == null) {
            listaCarrito.add(new Carrito(seleccionado, 1));
        } else {
            if (itemEncontrado.getCantidad() >= seleccionado.getCantidad()) {
                mostrarError("El libro seleccionado no tiene stock disponible.");
                return;
            }
            itemEncontrado.setCantidad(itemEncontrado.getCantidad() + 1);
        }
        tablaCarrito.refresh();
        actualizarTotal();
        mostrarMensaje("Libro agregado al carrito.");

    }

    @FXML
    private void onAumentarCantidad() {
        Carrito seleccionado = tablaCarrito.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Seleccione un libro del carrito.");
            return;
        }
        if (seleccionado.getCantidad() >= seleccionado.getLibro().getCantidad()) {
            mostrarError("Libro seleccionado sin stock disponible.");
            return;
        }
        seleccionado.setCantidad(seleccionado.getCantidad() + 1);

        tablaCarrito.refresh();
        actualizarTotal();
        mostrarMensaje("Cantidad aumentada correctamente");
    }

    @FXML
    private void onDisminuirCantidad() {
        Carrito seleccionado = tablaCarrito.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Seleccione un libro del carrito.");
            return;
        }
        if (seleccionado.getCantidad() == 1){
            listaCarrito.remove(seleccionado);
            actualizarTotal();
            return;
        }
        seleccionado.setCantidad(seleccionado.getCantidad() - 1);

        tablaCarrito.refresh();
        actualizarTotal();
        mostrarMensaje("Cantidad disminuida correctamente");
    }

    @FXML
    private void onConfirmarVenta() {
        if (listaCarrito.isEmpty()) {
            mostrarError("El carrito esta vacio.");
            return;
        }

        for (Carrito item : listaCarrito) {
            if (item.getCantidad() > item.getLibro().getCantidad()) {
                mostrarError("El libro " + item.getTitulo() + " no tiene stock suficiente.");
                return;
            }
        }

        List<Carrito> libroActualizados = new ArrayList<>();

        try {
            for (Carrito item : listaCarrito) {

                Libro libro = item.getLibro();

                libro.setCantidad(libro.getCantidad() - item.getCantidad());

                libroActualizados.add(item);

                repository.actualizar(libro);
            }

            mostrarMensaje("Venta realizada correctamente.");

            Stage escenario = (Stage) tablaCarrito.getScene().getWindow();
            escenario.close();
        } catch (PersistenciaException | IllegalArgumentException e) {

            for (Carrito item : libroActualizados) {
                Libro libro = item.getLibro();

                libro.setCantidad(libro.getCantidad() + item.getCantidad());

                try {
                    repository.actualizar(libro);
                } catch (PersistenciaException | IllegalArgumentException error) {
                    mostrarError("No se pudo restaurar el stock.");
                    return;
                }
            }
            mostrarError("No se pudo realizar la venta.");
        }
    }

    @FXML
    private void onCancelar() {
        listaCarrito.clear();
        actualizarTotal();

        Stage escenario = (Stage) tablaCarrito.getScene().getWindow();
        escenario.close();
    }

    private void actualizarTotal() {
        double total = 0;

        for (Carrito item : listaCarrito) {
            total += item.getSubtotal(chkCredencialEstudiante.isSelected());
        }
        lblTotalVenta.setText(String.format(Locale.GERMANY, "$%,.0f", total));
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
