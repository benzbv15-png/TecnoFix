package cl.duoc.tecnofix.controller;

import cl.duoc.tecnofix.model.Cliente;
import cl.duoc.tecnofix.model.DanoPantalla;
import cl.duoc.tecnofix.model.DatosInvalidosException;
import cl.duoc.tecnofix.model.Dispositivo;
import cl.duoc.tecnofix.model.EstadoOrden;
import cl.duoc.tecnofix.model.LimiteClienteException;
import cl.duoc.tecnofix.model.Notebook;
import cl.duoc.tecnofix.model.PersistenciaException;
import cl.duoc.tecnofix.model.Smartphone;
import cl.duoc.tecnofix.model.TipoAlmacenamiento;
import cl.duoc.tecnofix.repository.DispositivoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controlador de la vista secundaria de registro y edición de dispositivos (RF1, RF4, RF6, C7).
 */
public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private ComboBox<EstadoOrden> cmbEstado;
    @FXML private TextArea txtDescripcionFalla;

    // Sección cliente (existente o nuevo)
    @FXML private RadioButton rbClienteExistente;
    @FXML private RadioButton rbClienteNuevo;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private TextField txtRutNuevo;
    @FXML private TextField txtNombreNuevo;
    @FXML private TextField txtTelefonoNuevo;
    @FXML private VBox boxClienteNuevo;

    // Campos dinámicos Notebook
    @FXML private VBox boxNotebook;
    @FXML private TextField txtMemoriaRam;
    @FXML private ComboBox<TipoAlmacenamiento> cmbAlmacenamiento;

    // Campos dinámicos Smartphone
    @FXML private VBox boxSmartphone;
    @FXML private TextField txtTamanoPantalla;
    @FXML private ComboBox<DanoPantalla> cmbDanoPantalla;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final ToggleGroup grupoCliente = new ToggleGroup();
    private DispositivoRepository repository;
    private Dispositivo dispositivoEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Notebook", "Smartphone"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cmbAlmacenamiento.setItems(FXCollections.observableArrayList(TipoAlmacenamiento.values()));
        cmbDanoPantalla.setItems(FXCollections.observableArrayList(DanoPantalla.values()));

        rbClienteExistente.setToggleGroup(grupoCliente);
        rbClienteNuevo.setToggleGroup(grupoCliente);

        cmbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarCamposPorTipo(nuevo));
        grupoCliente.selectedToggleProperty().addListener((obs, ant, nuevo) -> actualizarSeccionCliente());

        cmbTipo.setValue("Notebook");
        cmbEstado.setValue(EstadoOrden.INGRESADO);
        cmbAlmacenamiento.setValue(TipoAlmacenamiento.SSD);
        cmbDanoPantalla.setValue(DanoPantalla.SIN_DANO);
        actualizarCamposPorTipo("Notebook");
    }

    public void inicializarDatos(DispositivoRepository repository, Dispositivo dispositivoEdicion) {
        this.repository = repository;
        this.dispositivoEdicion = dispositivoEdicion;
        cargarClientesExistentes();

        if (dispositivoEdicion == null) {
            lblTituloFormulario.setText("Registrar Nuevo Dispositivo");
            txtCodigo.setDisable(false);
            cmbTipo.setDisable(false);
            cmbEstado.setValue(EstadoOrden.INGRESADO);
            cmbEstado.setDisable(true);
            if (!cmbClientes.getItems().isEmpty()) {
                rbClienteExistente.setSelected(true);
                cmbClientes.getSelectionModel().selectFirst();
            } else {
                rbClienteNuevo.setSelected(true);
            }
        } else {
            lblTituloFormulario.setText("Editar Dispositivo " + dispositivoEdicion.getCodigo());
            precargarDatosEdicion(dispositivoEdicion);
        }
        actualizarSeccionCliente();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarClientesExistentes() {
        try {
            List<Cliente> clientes = repository.listarClientes();
            cmbClientes.setItems(FXCollections.observableArrayList(clientes));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes",
                    "No se pudo obtener la lista de clientes:\n" + e.getMessage());
        }
    }

    private void precargarDatosEdicion(Dispositivo d) {
        txtCodigo.setText(d.getCodigo());
        txtCodigo.setDisable(true);
        txtMarca.setText(d.getMarca());
        txtModelo.setText(d.getModelo());
        txtAnio.setText(String.valueOf(d.getAnio()));
        cmbEstado.setValue(d.getEstado());
        cmbEstado.setDisable(false);
        txtDescripcionFalla.setText(d.getDescripcionFalla());

        rbClienteExistente.setSelected(true);
        cmbClientes.setValue(d.getCliente());

        if (d instanceof Notebook nb) {
            cmbTipo.setValue("Notebook");
            txtMemoriaRam.setText(String.valueOf(nb.getMemoriaRam()));
            cmbAlmacenamiento.setValue(nb.getTipoAlmacenamiento());
        } else if (d instanceof Smartphone sp) {
            cmbTipo.setValue("Smartphone");
            txtTamanoPantalla.setText(String.valueOf(sp.getTamanoPantalla()));
            cmbDanoPantalla.setValue(sp.getDanoPantalla());
        }
        cmbTipo.setDisable(true);
        actualizarCamposPorTipo(cmbTipo.getValue());
    }

    /**
     * RF6: habilita solo los campos propios del tipo seleccionado y deshabilita los del otro.
     */
    private void actualizarCamposPorTipo(String tipo) {
        boolean esNotebook = "Notebook".equals(tipo);
        boxNotebook.setDisable(!esNotebook);
        txtMemoriaRam.setDisable(!esNotebook);
        cmbAlmacenamiento.setDisable(!esNotebook);

        boxSmartphone.setDisable(esNotebook);
        txtTamanoPantalla.setDisable(esNotebook);
        cmbDanoPantalla.setDisable(esNotebook);
    }

    private void actualizarSeccionCliente() {
        boolean esExistente = rbClienteExistente.isSelected();
        cmbClientes.setDisable(!esExistente);
        boxClienteNuevo.setDisable(esExistente);
        txtRutNuevo.setDisable(esExistente);
        txtNombreNuevo.setDisable(esExistente);
        txtTelefonoNuevo.setDisable(esExistente);
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = txtCodigo.getText();
            String tipo = cmbTipo.getValue();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int anio = parsearEntero(txtAnio.getText(), "Año");
            EstadoOrden estado = cmbEstado.getValue();
            String falla = txtDescripcionFalla.getText();

            boolean esClienteNuevo = rbClienteNuevo.isSelected();
            Cliente cliente;
            if (esClienteNuevo) {
                cliente = new Cliente(
                        txtRutNuevo.getText(),
                        txtNombreNuevo.getText(),
                        txtTelefonoNuevo.getText()
                );
            } else {
                cliente = cmbClientes.getValue();
                if (cliente == null) {
                    throw new DatosInvalidosException(
                            "Debe seleccionar un cliente existente o marcar la opción 'Registrar nuevo cliente'.");
                }
            }

            Dispositivo dispositivo;
            if ("Notebook".equals(tipo)) {
                int ram = parsearEntero(txtMemoriaRam.getText(), "Memoria RAM (GB)");
                TipoAlmacenamiento almacenamiento = cmbAlmacenamiento.getValue();
                if (dispositivoEdicion == null) {
                    dispositivo = new Notebook(codigo, marca, modelo, anio, falla, cliente, ram, almacenamiento);
                } else {
                    dispositivo = new Notebook(codigo, marca, modelo, anio, falla, estado, cliente, ram, almacenamiento);
                }
            } else if ("Smartphone".equals(tipo)) {
                double pantalla = parsearDecimal(txtTamanoPantalla.getText(), "Tamaño de pantalla (pulgadas)");
                DanoPantalla dano = cmbDanoPantalla.getValue();
                if (dispositivoEdicion == null) {
                    dispositivo = new Smartphone(codigo, marca, modelo, anio, falla, cliente, pantalla, dano);
                } else {
                    dispositivo = new Smartphone(codigo, marca, modelo, anio, falla, estado, cliente, pantalla, dano);
                }
            } else {
                throw new DatosInvalidosException("Debe seleccionar un tipo de dispositivo (Notebook o Smartphone).");
            }

            if (dispositivoEdicion == null) {
                repository.registrarDispositivo(dispositivo, esClienteNuevo);
            } else {
                String rutAnterior = dispositivoEdicion.getCliente().getRut();
                repository.actualizarDispositivo(dispositivo, rutAnterior, esClienteNuevo);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (DatosInvalidosException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (LimiteClienteException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Límite por cliente (Regla R2)", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudo guardar en MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private int parsearEntero(String texto, String nombreCampo) throws DatosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' debe ser un número entero válido.");
        }
    }

    private double parsearDecimal(String texto, String nombreCampo) throws DatosInvalidosException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new DatosInvalidosException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException(
                    "El campo '" + nombreCampo + "' debe ser un número decimal válido (ej. 6.5).");
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
