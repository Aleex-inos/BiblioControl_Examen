package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Dao.PersistenciaException;
import cl.duoc.BiblioControl.Modelo.Comic;
import cl.duoc.BiblioControl.Modelo.Libro;

import cl.duoc.BiblioControl.Modelo.LibroAcademico;
import cl.duoc.BiblioControl.Modelo.Novela;
import cl.duoc.BiblioControl.Repository.LibroRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import cl.duoc.BiblioControl.App;


import java.io.IOException;
import java.util.Locale;

import javafx.stage.Stage;



public class MainController {
    private final LibroRepository repository = new LibroRepository();

    @FXML private TextField txtBuscar;
    @FXML private Label lblMensaje;

    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnVentas;
    @FXML private Button btnReponer;

    @FXML private TableView<Libro> tablaLibros;
    @FXML private TableColumn<Libro, Integer> colID;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String>colAutor;
    @FXML private TableColumn<Libro, String> colTipo;
    @FXML private TableColumn<Libro, String> colDetalle;
    @FXML private TableColumn<Libro, Double> colPrecio;
    @FXML private TableColumn<Libro, Integer> colStock;

    private ObservableList<Libro> listaLibros;

    @FXML
    public void initialize(){
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(
                "Todos",
                Comic.TIPO,
                Novela.TIPO,
                LibroAcademico.TIPO
        ));

        cmbFiltroTipo.setValue("Todos");

        colID.setCellValueFactory( c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle().replace("|", "\n")));
        colPrecio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecio()));
        colPrecio.setCellFactory(col -> new TableCell<Libro, Double>() {
            @Override
            protected void updateItem(Double aDouble, boolean b) {
                super.updateItem(aDouble, b);
                setText(b || aDouble == null ? null :
                        "$" + String.format(Locale.GERMANY, "%,.0f", aDouble));
            }
        });

        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colStock.setCellFactory(col -> new TableCell<Libro, Integer>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);

                getStyleClass().removeAll("stock-bajo", "sin-stock");

                if (empty || stock == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(stock));

                    if (stock == 0) {
                        getStyleClass().add("sin-stock");
                    } else if (stock <= 5) {
                        getStyleClass().add("stock-bajo");
                    }
                }
            }
        });
        tablaLibros.setPlaceholder(new Label("Aun no hay ningun Libro que mostrar."));
        tablaLibros.setFixedCellSize(-1);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrarLibros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> filtrarLibros());

        cargarTabla();
    }

    @FXML
    private void onEliminar(){
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Seleccione un libro para eliminar.");
            return;
        }

        try {
            repository.eliminar(seleccionado.getId());
            if (cargarTabla()) {
                mostrarMensaje("Libro eliminado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onRegistrar(){
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registrar-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage= new Stage();
            stage.setTitle("Registrar Libro");
            stage.setScene(scene);
            stage.showAndWait();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No fue posible abrir la ventana de registro " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Seleccione un libro para editar.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registrar-view.fxml"));

            Scene scene = new Scene (loader.load());

            RegistrarController controller = loader.getController();
            controller.cargarLibro(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Editar libro");
            stage.setScene(scene);
            stage.showAndWait();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No se logro abrir la ventana. " + e.getMessage());
        }
    }

    @FXML
    private void onVentas() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/ventas-view.fxml"));

            Scene scene = new Scene (loader.load());

            Stage stage = new Stage();
            stage.setTitle("Ventas");
            stage.setScene(scene);
            stage.showAndWait();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No se logro abrir la ventana." + e.getMessage());
        }

    }

    @FXML
    private void onReponer() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Seleccione un libro para reponer.");
            return;
        }
        if (seleccionado instanceof Comic) {
            Comic comic = (Comic) seleccionado;

            if(comic.isEstaDescatalogado()) {
                mostrarError("No se puede reponer un comic descatalogado.");
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/reponer-view.fxml"));

            Scene scene = new Scene(loader.load());

            ReponerController controller = loader.getController();
            controller.cargarLibro(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Reposicion");
            stage.setScene(scene);
            stage.showAndWait();
            cargarTabla();
        } catch (IOException e) {
            mostrarError("No se logro abrir la ventana " + e.getMessage());
        }
    }

    private void filtrarLibros() {
        if (listaLibros == null) {
            return;
        }

        String texto = txtBuscar.getText().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();

        ObservableList<Libro> resultados = FXCollections.observableArrayList();

        for (Libro libro : listaLibros) {
            boolean coincideTexto =
                    libro.getTitulo().toLowerCase().contains(texto) ||
                            libro.getAutor().toLowerCase().contains(texto) ||
                            String.valueOf(libro.getId()).contains(texto);


            boolean coincideTipo =
                    tipo.equals("Todos") || tipo.equals(libro.getTipo());

            if (coincideTexto && coincideTipo) {
                resultados.add(libro);
            }
        }
        tablaLibros.setItems(resultados);
    }

    private boolean cargarTabla(){
        try{
            listaLibros = FXCollections.observableArrayList(repository.obtenerTodos());
            tablaLibros.setItems(listaLibros);
            filtrarLibros();
            mostrarMensaje("CONEXIÓN EXITOSA A LA BASE DE DATOS");
            return true;
        }catch (PersistenciaException e) {
            if (listaLibros != null){
                listaLibros.clear();
            }

            tablaLibros.getItems().clear();
            mostrarError("Problemas al leer la informacion " + e.getMessage());
            return false;
        }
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