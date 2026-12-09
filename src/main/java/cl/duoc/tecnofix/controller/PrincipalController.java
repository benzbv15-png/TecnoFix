package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.PersistenciaException;
import cl.duoc.tecnofix.repository.DispositivoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal de TecnoFix (MVC).
 * Interactúa únicamente con DispositivoRepository sin contener lógica SQL.
 */
public class PrincipalController {

    private static final NumberFormat FORMATO_CLP = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    static {
        FORMATO_CLP.setMaximumFractionDigits(0);
    }

    @FXML private TextField txtBusqueda;
    @FXML private TableView<Dispositivo> tblDispositivos;
    @FXML private TableColumn<Dispositivo, String> colCodigo;
    @FXML private TableColumn<Dispositivo, String> colTipo;
    @FXML private TableColumn<Dispositivo, String> colEquipo;
    @FXML private TableColumn<Dispositivo, String> colCliente;
    @FXML private TableColumn<Dispositivo, String> colEstado;
    @FXML private TableColumn<Dispositivo, String> colCosto;

    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnDiagnostico;

    @FXML private Label lblTotalDispositivos;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblEstadoConexion;

    private DispositivoRepository repository;
    private final ObservableList<Dispositivo> listaObservable = FXCollections.observableArrayList();
    private FilteredList<Dispositivo> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusquedaEnTiempoReal();
        configurarSeleccionTabla();
    }

    public void setRepository(DispositivoRepository repository) {
        this.repository = repository;
        recargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoDispositivo()));
        colEquipo.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMarca() + " " + data.getValue().getModelo() + " (" + data.getValue().getAnio() + ")"));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCliente().getNombreCompleto() + " - " + data.getValue().getCliente().getRut()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(data -> new SimpleStringProperty(
                FORMATO_CLP.format(data.getValue().calcularCostoReparacion())));
    }

    private void configurarBusquedaEnTiempoReal() {
        listaFiltrada = new FilteredList<>(listaObservable, p -> true);

        txtBusqueda.textProperty().addListener((obs, valorAnterior, valorNuevo) -> {
            String filtro = (valorNuevo == null) ? "" : valorNuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(dispositivo -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = dispositivo.getCodigo().toLowerCase().contains(filtro);
                boolean coincideRut = dispositivo.getCliente().getRut().toLowerCase().contains(filtro);
                boolean coincideNombre = dispositivo.getCliente().getNombreCompleto().toLowerCase().contains(filtro);
                return coincideCodigo || coincideRut || coincideNombre;
            });
        });

        SortedList<Dispositivo> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tblDispositivos.comparatorProperty());
        tblDispositivos.setItems(listaOrdenada);
    }

    private void configurarSeleccionTabla() {
        btnEditar.setDisable(true);
        btnEliminar.setDisable(true);
        btnDiagnostico.setDisable(true);

        tblDispositivos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            boolean sinSeleccion = (sel == null);
            btnEditar.setDisable(sinSeleccion);
            btnEliminar.setDisable(sinSeleccion);
            btnDiagnostico.setDisable(sinSeleccion);
        });
    }

    public void recargarDatos() {
        try {
            listaObservable.setAll(repository.cargarTodos());
            actualizarIndicadores();
            lblEstadoConexion.setText("Conectado a MySQL (tecnofix)");
            lblEstadoConexion.getStyleClass().removeAll("estado-error");
            if (!lblEstadoConexion.getStyleClass().contains("estado-ok")) {
                lblEstadoConexion.getStyleClass().add("estado-ok");
            }
        } catch (PersistenciaException e) {
            listaObservable.clear();
            actualizarIndicadores();
            lblEstadoConexion.setText("Sin conexión a MySQL: verifique XAMPP/MySQL");
            lblEstadoConexion.getStyleClass().removeAll("estado-ok");
            if (!lblEstadoConexion.getStyleClass().contains("estado-error")) {
                lblEstadoConexion.getStyleClass().add("estado-error");
            }
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    "No se pudieron cargar los dispositivos desde MySQL:\n" + e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        int totalDispositivos = repository.contarTotalDispositivos();
        int sumaCostos = repository.calcularTotalCostos();
        lblTotalDispositivos.setText(String.valueOf(totalDispositivos));
        lblSumaCostos.setText(FORMATO_CLP.format(sumaCostos));
    }

    @FXML
    private void handleRegistrar() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditar() {
        Dispositivo seleccionado = tblDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione un dispositivo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminar() {
        Dispositivo seleccionado = tblDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione un dispositivo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el dispositivo " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Equipo: " + seleccionado.getTipoDispositivo() + " "
                + seleccionado.getMarca() + " " + seleccionado.getModelo()
                + "\nCliente: " + seleccionado.getCliente().getNombreCompleto()
                + "\nEsta acción eliminará el registro permanentemente de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarDispositivo(seleccionado.getCodigo());
                recargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                        "No fue posible eliminar el dispositivo:\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerDiagnostico() {
        Dispositivo seleccionado = tblDispositivos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION,
                "Resumen de Diagnóstico - " + seleccionado.getCodigo(),
                seleccionado.generarResumenDiagnostico(true));
    }

    private void abrirFormulario(Dispositivo dispositivoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/tecnofix/view/formulario.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, dispositivoAEditar);

            Stage stage = new Stage();
            stage.setTitle(dispositivoAEditar == null
                    ? "TecnoFix - Registrar Dispositivo"
                    : "TecnoFix - Editar Dispositivo " + dispositivoAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tblDispositivos.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/cl/duoc/tecnofix/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir la ventana de formulario:\n" + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
