package cl.duoc.muscleexport.controller;

import cl.duoc.muscleexport.model.Cliente;
import cl.duoc.muscleexport.model.Maquina;
import cl.duoc.muscleexport.model.MaquinaCardio;
import cl.duoc.muscleexport.model.MaquinaFuerza;
import cl.duoc.muscleexport.repository.MuscleRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class FormularioMaquinaController {
    @FXML private Label labelTituloFormulario;
    @FXML private VBox vboxCardio;
    @FXML private VBox vboxFuerza;

    @FXML private TextField textFieldCodigo;
    @FXML private TextField textFieldModelo;
    @FXML private TextField textFieldPrecioBase;
    @FXML private DatePicker datePickerFechaEnvio;
    @FXML private ComboBox<String> comboBoxEstado;
    @FXML private ComboBox<Cliente> comboBoxCliente;
    @FXML private ComboBox<String> comboBoxTipo;

    @FXML private VBox vboxNuevoCliente;
    @FXML private TextField textFieldNuevoCodCliente;
    @FXML private TextField textFieldNuevoNombreEmpresa;
    @FXML private TextField textFieldNuevoPais;

    @FXML private TextField textFieldVelocidad;
    @FXML private ComboBox<String> comboBoxPantalla;

    @FXML private TextField textFieldPesoCarga;
    @FXML private ComboBox<String> comboBoxZonaMuscular;

    @FXML private Label labelMensajeForm;

    private final MuscleRepository repository = new MuscleRepository();
    private boolean modoEdicion = false;
    private boolean guardado = false;

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    public void initialize() {
        cargarClientes();
        comboBoxTipo.getItems().addAll("CARDIO", "FUERZA");
        comboBoxEstado.getItems().addAll("Pendiente", "En Aduana", "Enviada");
        comboBoxEstado.setValue("Pendiente");
        comboBoxPantalla.getItems().addAll("Básica", "Táctil");
        comboBoxZonaMuscular.getItems().addAll("Superior", "Inferior");

        vboxCardio.setDisable(true);
        vboxFuerza.setDisable(true);
        vboxNuevoCliente.setVisible(false);
        vboxNuevoCliente.setManaged(false);
    }

    public void cargarClientes() {
        try {
            ArrayList<Cliente> clientes = repository.obtenerClientes();
            comboBoxCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (SQLException ex) {
            labelMensajeForm.setText("Error al cargar clientes: " + ex.getMessage());
        }
    }

    @FXML
    protected void toggleNuevoCliente() {
        boolean visible = !vboxNuevoCliente.isVisible();
        vboxNuevoCliente.setVisible(visible);
        vboxNuevoCliente.setManaged(visible);
    }

    @FXML
    protected void guardarClienteRapido() {
        if (textFieldNuevoCodCliente.getText().isBlank() ||
            textFieldNuevoNombreEmpresa.getText().isBlank() ||
            textFieldNuevoPais.getText().isBlank()) {
            labelMensajeForm.setText("Complete los datos del nuevo cliente");
            return;
        }
        String cod = textFieldNuevoCodCliente.getText().trim().toUpperCase();
        String emp = textFieldNuevoNombreEmpresa.getText().trim();
        String pais = textFieldNuevoPais.getText().trim();

        try {
            if (repository.obtenerCliente(cod) != null) {
                labelMensajeForm.setText("Ya existe un cliente con ese código");
                return;
            }
            Cliente nuevo = new Cliente(cod, emp, pais);
            if (repository.agregarCliente(nuevo)) {
                cargarClientes();
                for (int i = 0; i < comboBoxCliente.getItems().size(); i++) {
                    if (comboBoxCliente.getItems().get(i).getCodigoCliente().equals(cod)) {
                        comboBoxCliente.setValue(comboBoxCliente.getItems().get(i));
                    }
                }
                textFieldNuevoCodCliente.clear();
                textFieldNuevoNombreEmpresa.clear();
                textFieldNuevoPais.clear();
                vboxNuevoCliente.setVisible(false);
                vboxNuevoCliente.setManaged(false);
                labelMensajeForm.setText("Cliente registrado y seleccionado");
            }
        } catch (SQLException ex) {
            labelMensajeForm.setText("Error al guardar cliente: " + ex.getMessage());
        }
    }

    @FXML
    protected void seleccionarTipo() {
        String tipo = comboBoxTipo.getValue();
        vboxCardio.setDisable(true);
        vboxFuerza.setDisable(true);
        textFieldVelocidad.clear();
        comboBoxPantalla.getSelectionModel().clearSelection();
        textFieldPesoCarga.clear();
        comboBoxZonaMuscular.getSelectionModel().clearSelection();

        if (tipo != null) {
            if (tipo.equals("CARDIO")) {
                vboxCardio.setDisable(false);
            } else if (tipo.equals("FUERZA")) {
                vboxFuerza.setDisable(false);
            }
        }
    }

    public void cargarDatosParaEditar(Maquina m) {
        modoEdicion = true;
        labelTituloFormulario.setText("Editar Máquina");
        textFieldCodigo.setText(m.getCodigo());
        textFieldCodigo.setDisable(true);
        textFieldModelo.setText(m.getModelo());
        textFieldPrecioBase.setText(m.getPrecioBase() + "");
        datePickerFechaEnvio.setValue(m.getFechaEnvio());
        comboBoxEstado.setValue(m.getEstado());

        for (int i = 0; i < comboBoxCliente.getItems().size(); i++) {
            if (comboBoxCliente.getItems().get(i).getCodigoCliente().equals(m.getCliente().getCodigoCliente())) {
                comboBoxCliente.setValue(comboBoxCliente.getItems().get(i));
            }
        }

        if (m instanceof MaquinaCardio mc) {
            comboBoxTipo.setValue("CARDIO");
            vboxCardio.setDisable(false);
            vboxFuerza.setDisable(true);
            textFieldVelocidad.setText(mc.getVelocidadMaxima() + "");
            comboBoxPantalla.setValue(mc.getTipoPantalla());
        } else if (m instanceof MaquinaFuerza mf) {
            comboBoxTipo.setValue("FUERZA");
            vboxCardio.setDisable(true);
            vboxFuerza.setDisable(false);
            textFieldPesoCarga.setText(mf.getPesoCargaMax() + "");
            comboBoxZonaMuscular.setValue(mf.getZonaMuscular());
        }
    }

    @FXML
    protected void guardarMaquina() {
        try {
            if (textFieldCodigo.getText().isBlank() || textFieldModelo.getText().isBlank() ||
                textFieldPrecioBase.getText().isBlank() || datePickerFechaEnvio.getValue() == null ||
                comboBoxEstado.getValue() == null || comboBoxCliente.getValue() == null ||
                comboBoxTipo.getValue() == null) {
                labelMensajeForm.setText("Complete todos los campos obligatorios");
                return;
            }

            String codigo = textFieldCodigo.getText().trim();
            if (!modoEdicion) {
                if (codigo.length() != 6) {
                    labelMensajeForm.setText("El código debe tener 6 caracteres (Ej: CAR101)");
                    return;
                }
                for (int i = 0; i < 3; i++) {
                    if (!Character.isUpperCase(codigo.charAt(i))) {
                        labelMensajeForm.setText("Los primeros 3 caracteres deben ser letras mayúsculas");
                        return;
                    }
                }
                for (int i = 3; i < 6; i++) {
                    if (!Character.isDigit(codigo.charAt(i))) {
                        labelMensajeForm.setText("Los últimos 3 caracteres deben ser números");
                        return;
                    }
                }
                if (repository.obtenerMaquina(codigo) != null) {
                    labelMensajeForm.setText("Ya existe una máquina con ese código");
                    return;
                }
            }

            String modelo = textFieldModelo.getText().trim();
            int precioBase = Integer.parseInt(textFieldPrecioBase.getText().trim());
            if (precioBase < 500 || precioBase > 10000) {
                labelMensajeForm.setText("El precio base debe estar entre 500 y 10000");
                return;
            }

            LocalDate fechaEnvio = datePickerFechaEnvio.getValue();
            LocalDate hoy = LocalDate.now();
            if (fechaEnvio.isBefore(hoy) || fechaEnvio.isAfter(hoy.plusYears(1))) {
                labelMensajeForm.setText("La fecha debe estar entre hoy y 1 año máximo");
                return;
            }

            String estado = comboBoxEstado.getValue();
            Cliente cliente = comboBoxCliente.getValue();
            String tipo = comboBoxTipo.getValue();

            boolean verificarLimite = true;
            if (modoEdicion) {
                Maquina anterior = repository.obtenerMaquina(codigo);
                if (anterior != null && anterior.getCliente().getCodigoCliente().equals(cliente.getCodigoCliente())) {
                    verificarLimite = false;
                }
            }
            if (verificarLimite) {
                ArrayList<Maquina> todas = repository.obtenerMaquinas();
                int contador = 0;
                for (int i = 0; i < todas.size(); i++) {
                    if (todas.get(i).getCliente().getCodigoCliente().equals(cliente.getCodigoCliente())) {
                        contador++;
                    }
                }
                if (contador >= 5) {
                    labelMensajeForm.setText("El cliente ya tiene el máximo de 5 máquinas");
                    return;
                }
            }

            Maquina maquina = null;
            if (tipo.equals("CARDIO")) {
                if (textFieldVelocidad.getText().isBlank() || comboBoxPantalla.getValue() == null) {
                    labelMensajeForm.setText("Complete los datos de Cardio");
                    return;
                }
                int velocidad = Integer.parseInt(textFieldVelocidad.getText().trim());
                if (velocidad < 10 || velocidad > 30) {
                    labelMensajeForm.setText("La velocidad debe estar entre 10 y 30");
                    return;
                }
                String pantalla = comboBoxPantalla.getValue();
                maquina = new MaquinaCardio(codigo, modelo, precioBase, fechaEnvio, estado, cliente, velocidad, pantalla);
            } else if (tipo.equals("FUERZA")) {
                if (textFieldPesoCarga.getText().isBlank() || comboBoxZonaMuscular.getValue() == null) {
                    labelMensajeForm.setText("Complete los datos de Fuerza");
                    return;
                }
                int pesoCarga = Integer.parseInt(textFieldPesoCarga.getText().trim());
                if (pesoCarga < 50 || pesoCarga > 300) {
                    labelMensajeForm.setText("El peso debe estar entre 50 y 300");
                    return;
                }
                String zona = comboBoxZonaMuscular.getValue();
                maquina = new MaquinaFuerza(codigo, modelo, precioBase, fechaEnvio, estado, cliente, pesoCarga, zona);
            }

            boolean resp = modoEdicion ? repository.modificarMaquina(maquina) : repository.agregarMaquina(maquina);
            if (resp) {
                guardado = true;
                cerrarVentana();
            } else {
                labelMensajeForm.setText("No se pudo guardar la máquina");
            }
        } catch (NumberFormatException e) {
            labelMensajeForm.setText("Ingrese valores numéricos válidos");
        } catch (SQLException ex) {
            labelMensajeForm.setText("Error de base de datos: " + ex.getMessage());
        }
    }

    @FXML
    protected void cancelar() {
        guardado = false;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) textFieldCodigo.getScene().getWindow();
        stage.close();
    }
}
