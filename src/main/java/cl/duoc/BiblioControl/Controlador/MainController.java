package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Modelo.Libro;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;

public class MainController {

    @FXML private TextField txtBuscar;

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
    }



}
