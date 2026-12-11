package cl.duoc.muscleexport.controller;

import cl.duoc.muscleexport.App;
import cl.duoc.muscleexport.model.Cliente;
import cl.duoc.muscleexport.model.Maquina;
import cl.duoc.muscleexport.repository.MuscleRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

public class MuscleController {
    @FXML private TextField textFieldBuscarCodigo;
    @FXML private ComboBox<String> comboBoxFiltroTipo;

    @FXML private Label labelMensaje;
    @FXML private Label labelCantidadMaquinas;

    @FXML private TableView<Maquina> tableViewMaquinas;
    @FXML private TableColumn<Maquina, String> tableColumnCodigo;
    @FXML private TableColumn<Maquina, String> tableColumnModelo;
    @FXML private TableColumn<Maquina, Integer> tableColumnPrecioBase;
    @FXML private TableColumn<Maquina, LocalDate> tableColumnFechaEnvio;
    @FXML private TableColumn<Maquina, String> tableColumnEstado;
    @FXML private TableColumn<Maquina, String> tableColumnTipo;
    @FXML private TableColumn<Maquina, String> tableColumnCliente;
    @FXML private TableColumn<Maquina, Integer> tableColumnImpuesto;
    @FXML private TableColumn<Maquina, Integer> tableColumnCostoTotal;

    private final MuscleRepository repository = new MuscleRepository();
    private ObservableList<Maquina> listaObservableMaquinas = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        comboBoxFiltroTipo.getItems().addAll("Todos", "CARDIO", "FUERZA");
        comboBoxFiltroTipo.setValue("Todos");
        cargarTabla();
    }

    public void cargarTabla() {
        try {
            tableColumnCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
            tableColumnModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
            tableColumnPrecioBase.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
            tableColumnFechaEnvio.setCellValueFactory(new PropertyValueFactory<>("fechaEnvio"));
            tableColumnEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
            tableColumnTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
            tableColumnCliente.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
            tableColumnImpuesto.setCellValueFactory(new PropertyValueFactory<>("impuestoAduana"));
            tableColumnCostoTotal.setCellValueFactory(new PropertyValueFactory<>("costoTotal"));

            ArrayList<Maquina> maquinas = repository.obtenerMaquinas();
            listaObservableMaquinas = FXCollections.observableArrayList(maquinas);
            filtrarEnTiempoReal();
        } catch (SQLException ex) {
            mostrarMensaje("Error al cargar máquinas: " + ex.getMessage());
        }
    }

    @FXML
    protected void abrirRegistrarMaquina() {
        abrirFormularioSecundario(null);
    }

    @FXML
    protected void abrirEditarMaquina() {
        Maquina seleccionada = tableViewMaquinas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            labelMensaje.setText("Seleccione una máquina de la tabla para editar");
            return;
        }
        abrirFormularioSecundario(seleccionada);
    }

    private void abrirFormularioSecundario(Maquina maquinaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-maquina-view.fxml"));
            Scene scene = new Scene(loader.load(), 460, 620);
            scene.getStylesheets().add(App.class.getResource("view/estilos.css").toExternalForm());

            FormularioMaquinaController controller = loader.getController();
            if (maquinaEditar != null) {
                controller.cargarDatosParaEditar(maquinaEditar);
            }

            Stage modal = new Stage();
            modal.setTitle(maquinaEditar == null ? "Registrar Nueva Máquina" : "Editar Máquina");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();

            if (controller.isGuardado()) {
                cargarTabla();
                labelMensaje.setText(maquinaEditar == null ? "Máquina registrada correctamente" : "Máquina modificada correctamente");
            }
        } catch (IOException ex) {
            mostrarMensaje("Error al abrir el formulario: " + ex.getMessage());
        }
    }

    @FXML
    protected void eliminarMaquina() {
        Maquina seleccionada = tableViewMaquinas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            labelMensaje.setText("Seleccione una máquina de la tabla para eliminar");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar la máquina " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Modelo: " + seleccionada.getModelo());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean resp = repository.eliminarMaquina(seleccionada.getCodigo());
                if (resp) {
                    mostrarMensaje("MAQUINA ELIMINADA");
                    cargarTabla();
                } else {
                    mostrarMensaje("MAQUINA NO ELIMINADA");
                }
            } catch (SQLException ex) {
                labelMensaje.setText("Error de base de datos: " + ex.getMessage());
            }
        }
    }

    @FXML
    protected void filtrarEnTiempoReal() {
        String texto = textFieldBuscarCodigo.getText().trim().toLowerCase();
        String tipo = comboBoxFiltroTipo.getValue();

        ArrayList<Maquina> filtradas = new ArrayList<>();
        for (int i = 0; i < listaObservableMaquinas.size(); i++) {
            Maquina m = listaObservableMaquinas.get(i);
            boolean coincideTipo = (tipo == null || tipo.equals("Todos") || m.getTipo().equals(tipo));

            Cliente c = m.getCliente();
            String nombreCliente = (c != null) ? c.getNombreEmpresa().toLowerCase() : "";
            String codCliente = (c != null) ? c.getCodigoCliente().toLowerCase() : "";

            boolean coincideTexto = texto.isEmpty() ||
                    m.getCodigo().toLowerCase().contains(texto) ||
                    nombreCliente.contains(texto) ||
                    codCliente.contains(texto);

            if (coincideTipo && coincideTexto) {
                filtradas.add(m);
            }
        }

        ObservableList<Maquina> data = FXCollections.observableArrayList(filtradas);
        tableViewMaquinas.setItems(data);
        labelCantidadMaquinas.setText(String.valueOf(data.size()));
    }

    @FXML
    protected void filtrarPorTipo() {
        filtrarEnTiempoReal();
    }

    @FXML
    protected void listarTodasMaquinas() {
        textFieldBuscarCodigo.clear();
        comboBoxFiltroTipo.setValue("Todos");
        cargarTabla();
        labelMensaje.setText("Mostrando todas las máquinas");
    }

    public void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setContentText(mensaje);
        alerta.show();
    }
}
