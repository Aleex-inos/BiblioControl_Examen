package cl.duoc.BiblioControl.Controlador;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.AnchorPane;
import javafx.collections.FXCollections;
import cl.duoc.BiblioControl.Modelo.Comic;
import cl.duoc.BiblioControl.Modelo.Novela;
import cl.duoc.BiblioControl.Modelo.LibroAcademico;


public class RegistrarController {

    @FXML
    private ComboBox<String> cmbRegistrarTipo;
    @FXML
    private TextField txtRegistrarTitulo;
    @FXML
    private TextField txtRegistrarAutor;
    @FXML
    private TextField txtRegistrarStock;
    @FXML
    private AnchorPane panelNovela;
    @FXML
    private AnchorPane panelComic;
    @FXML
    private AnchorPane panelAcademico;
    @FXML
    private TextField txtRegistrarGenero;
    @FXML
    private CheckBox chkEdicionBolsillo;
    @FXML
    private CheckBox chkTieneIlustraciones;
    @FXML
    private CheckBox chkEsColeccionista;
    @FXML
    private CheckBox chkEsDescatalogado;
    @FXML
    private TextField txtRegistrarAreaConocimiento;
    @FXML
    private Button btnCompletarRegistro;
    @FXML
    private Button btnCancelarRegistro;

    @FXML
    public void initialize() {
        cmbRegistrarTipo.setItems(FXCollections.observableArrayList(
                Comic.TIPO,
                Novela.TIPO,
                LibroAcademico.TIPO
        ));
        cmbRegistrarTipo.valueProperty().addListener(
                (observable, anterior, nuevo) -> actualizarFormulario()
        );
        actualizarFormulario();
}
private void actualizarFormulario() {
        String tipo = cmbRegistrarTipo.getValue();
        boolean esNovela = Novela.TIPO.equals(tipo);
        boolean esComic = Comic.TIPO.equals(tipo);
        boolean esAcademico = LibroAcademico.TIPO.equals(tipo);

        panelNovela.setVisible(esNovela);
        panelNovela.setManaged(esNovela);

        panelComic.setVisible(esComic);
        panelComic.setManaged(esComic);

        panelAcademico.setVisible(esAcademico);
        panelAcademico.setManaged(esAcademico);

}




}