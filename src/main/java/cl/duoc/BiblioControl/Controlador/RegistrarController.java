package cl.duoc.BiblioControl.Controlador;

import cl.duoc.BiblioControl.Modelo.Libro;
import cl.duoc.BiblioControl.Modelo.LibroAcademico;
import cl.duoc.BiblioControl.Modelo.Comic;
import cl.duoc.BiblioControl.Modelo.Novela;


import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class RegistrarController {

    @FXML private ComboBox<String> cmbRegistrarTipo;
    @FXML private TextField txtRegistrarTitulo;
    @FXML private TextField txtRegistrarAutor;
    @FXML private TextField txtRegistrarStock;
    @FXML private TextField txtRegistrarGenero;
    @FXML private TextField txtRegistrarAreaConocimiento;
    @FXML private Label lblMensaje;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelar;
    @FXML private AnchorPane panelNovela;
    @FXML private AnchorPane panelComic;
    @FXML private AnchorPane panelAcademico;
    @FXML private CheckBox chkEdicionBolsillo;
    @FXML private CheckBox chkTieneIlustraciones;
    @FXML private CheckBox chkEsColeccionista;
    @FXML private CheckBox chkEsDescatalogado;

    private Libro libro;
    private boolean modoEdicion = false;

    @FXML
    public void initialize() {
        cmbRegistrarTipo.getItems().addAll(
                Comic.TIPO,
                LibroAcademico.TIPO,
                Novela.TIPO
        );
        cmbRegistrarTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarPanel(nuevo));
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    @FXML
    private void onConfirmar() {

        String tipo = cmbRegistrarTipo.getValue();
        String titulo = txtRegistrarTitulo.getText().trim();
        String autor = txtRegistrarAutor.getText().trim();
        String textoStock = txtRegistrarStock.getText().trim();

        if (tipo == null || titulo.isBlank() || autor.isBlank()) {
            mostrarError("Complete todos los campos.");
            return;
        }
        try {
            Libro guardarLibro;
            if (modoEdicion) {
                guardarLibro = crearLibro(tipo, titulo, autor, libro.getCantidad());

                guardarLibro.setId(libro.getId());
                repository.actualizar(guardarLibro);

            } else {

                if (textoStock.isBlank()) {
                    mostrarError("Complete todos los campos.");
                    return;
                }

                int stock;

                try {
                    stock = Integer.parseInt(textoStock);
                } catch (NumberFormatException e) {
                    mostrarError("Ingrese un numero valido.");
                    return;
                }

                if (stock < 1) {
                    mostrarError("El valor debe ser mayor a 0.");
                    return;
                }
                guardarLibro = crearLibro(tipo, titulo, autor, stock);
                repository.insertar(guardarLibro);
            }
            mostrarMensaje("Datos guardados correctamente.");
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    private Libro crearLibro(String tipo, String titulo, String autor, int stock) {
        if (tipo.equals(Novela.TIPO)) {

            boolean bolsillo = chkEdicionBolsillo.isSelected();
            boolean ilustraciones = chkTieneIlustraciones.isSelected();
            String genero = txtRegistrarGenero.getText().trim();

            return new Novela(titulo, autor, stock, genero, bolsillo, ilustraciones);

        } else if (tipo.equals(Comic.TIPO)) {

            boolean coleccionable = chkEsColeccionista.isSelected();
            boolean descatalogado = chkEsDescatalogado.isSelected();

            return new Comic(titulo, autor, stock, coleccionable, descatalogado);

        } else if (tipo.equals(LibroAcademico.TIPO)) {

            String areaConocimiento = txtRegistrarAreaConocimiento.getText().trim();

            return new LibroAcademico(titulo, autor, stock, areaConocimiento);
        }
        throw new IllegalArgumentException("Seleccione un tipo de libro valido.");
    }

    public void cargarLibro(Libro libro) {
        this.libro = libro;
        modoEdicion = true;

        txtRegistrarTitulo.setText(libro.getTitulo());
        txtRegistrarAutor.setText(libro.getAutor());
        txtRegistrarStock.setText(String.valueOf(libro.getCantidad()));

        cmbRegistrarTipo.setValue(libro.getTipo());
        cmbRegistrarTipo.setDisable(true);
        txtRegistrarStock.setDisable(true);

        if (libro instanceof Novela) {
            Novela novela = (Novela) libro;

            chkEdicionBolsillo.setSelected(novela.isEdicionBolsillo());
            chkTieneIlustraciones.setSelected(novela.isTieneIlustraciones());
            txtRegistrarGenero.setText(novela.getGenero());

        } else if (libro instanceof Comic) {
            Comic comic = (Comic) libro;

            chkEsColeccionista.setSelected(comic.isEsColeccionable());
            chkEsDescatalogado.setSelected(comic.isEstaDescatalogado());
        }else if (libro instanceof LibroAcademico) {

            LibroAcademico libroAcademico = (LibroAcademico) libro;

            txtRegistrarAreaConocimiento.setText(libroAcademico.getAreaConocimiento());
        }
        mostrarMensaje("Editando libro");
    }

    private void mostrarPanel(String tipo) {
        panelNovela.setVisible(false);
        panelNovela.setManaged(false);
        panelComic.setVisible(false);
        panelComic.setManaged(false);
        panelAcademico.setVisible(false);
        panelAcademico.setManaged(false);

        if (tipo == null) {
            return;
        }

        if (tipo.equals(Novela.TIPO)){
            panelNovela.setVisible(true);
            panelNovela.setManaged(true);
        } else if (tipo.equals(Comic.TIPO)){
            panelComic.setVisible(true);
            panelComic.setManaged(true);
        } else if (tipo.equals(LibroAcademico.TIPO)){
            panelAcademico.setVisible(true);
            panelAcademico.setManaged(true);
        }
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) txtRegistrarTitulo.getScene().getWindow();
        escenario.close();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje("Error : " + mensaje);
    }
}
