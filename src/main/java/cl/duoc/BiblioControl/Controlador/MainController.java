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
import javafx.fxml.FXML;
import javafx.scene.control.*;
import cl.duoc.BiblioControl.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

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
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colPrecio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPrecio()));
        colStock.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        tablaLibros.setPlaceholder(new Label("Aun no hay ningun Libro que mostrar."));

        cargarTabla();
    }

    private void filtrarTabla() {
    }

    private void cargarTabla(){
        try{
            tablaLibros.setItems(FXCollections.observableArrayList(repository.obtenerTodos()));
            mostrarMensaje("CONECXIÓN EXITOSA A LA BASE DE DATOS");
        }catch (PersistenciaException e) {
            tablaLibros.getItems().clear();
            mostrarError("Problemas al leer la información: " + e.getMessage());
        }
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje("Error : " + mensaje);
    }

    @FXML
    private void abrirRegistro(){
        try{
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registrar-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage= new Stage();
            stage.setTitle("Registrar Libro");
            stage.setScene(scene);
            stage.show();
        }catch (IOException e){
            mostrarError("Mo fue posible abrir la venta de registro:" + e.getMessage());

        }

    }

}
//stage.setTitle("Registrar libro");
//            stage.setScene(scene);
//            stage.show();