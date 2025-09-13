/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agenda_javafx;

/**
 *
 * @author Asus TUF
 */
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

public class PersonaController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtTelefono;
    @FXML private TableView<Persona> tablePersonas;
    @FXML private TableColumn<Persona, Integer> colId;
    @FXML private TableColumn<Persona, String> colNombre;
    @FXML private TableColumn<Persona, String> colDireccion;
    @FXML private ListView<String> listTelefonos;

    private PersonaDao personaDao;
    private ObservableList<Persona> personas = FXCollections.observableArrayList();
    private ObservableList<String> telefonos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Configuración: usar variables de entorno (puedes cambiarlas)
        String url = System.getenv().getOrDefault("AGENDA_DB_URL", "jdbc:mariadb://localhost:3306/agenda");
        String user = System.getenv().getOrDefault("AGENDA_DB_USER", "usuario1");
        String pass = System.getenv().getOrDefault("AGENDA_DB_PASS", "superpassword");

        personaDao = new PersonaDao(new Database(url, user, pass));

        colId.setCellValueFactory(cell -> javafx.beans.property.SimpleObjectProperty.<Integer>simpleObjectProperty(cell.getValue().getId()));
        colNombre.setCellValueFactory(cell -> javafx.beans.property.SimpleStringProperty.<String>simpleStringProperty(cell.getValue().getNombre()));
        colDireccion.setCellValueFactory(cell -> javafx.beans.property.SimpleStringProperty.<String>simpleStringProperty(cell.getValue().getDireccion()));

        tablePersonas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) loadPersonaToForm(newSel);
        });

        tablePersonas.setItems(personas);
        listTelefonos.setItems(telefonos);

        // Cargar lista inicial (en background)
        Platform.runLater(this::onActualizar);
    }

    private void loadPersonaToForm(Persona p) {
        txtNombre.setText(p.getNombre());
        txtDireccion.setText(p.getDireccion());
        telefonos.clear();
        for (Telefono t : p.getTelefonos()) {
            telefonos.add(t.getTelefono());
        }
    }

    @FXML
    public void onAgregarTelefono() {
        String tel = txtTelefono.getText().trim();
        if (!tel.isEmpty()) {
            telefonos.add(tel);
            txtTelefono.clear();
        }
    }

    @FXML
    public void onEliminarTelefono() {
        String sel = listTelefonos.getSelectionModel().getSelectedItem();
        if (sel != null) telefonos.remove(sel);
    }

    @FXML
    public void onNuevo() {
        tablePersonas.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtDireccion.clear();
        telefonos.clear();
    }

    @FXML
    public void onGuardar() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            showAlert("Validación", "El nombre es obligatorio");
            return;
        }
        Persona p = tablePersonas.getSelectionModel().getSelectedItem();
        boolean esNuevo = p == null;
        if (esNuevo) {
            p = new Persona();
        }
        p.setNombre(nombre);
        p.setDireccion(txtDireccion.getText().trim());
        p.getTelefonos().clear();
        for (String t : telefonos) p.getTelefonos().add(new Telefono(p.getId(), t));

        try {
            if (esNuevo) {
                personaDao.create(p);
            } else {
                personaDao.update(p);
            }
            onActualizar();
            showAlert("Operación", "Guardado correctamente");
        } catch (SQLException ex) {
            showAlert("Error BD", ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML
    public void onEliminar() {
        Persona p = tablePersonas.getSelectionModel().getSelectedItem();
        if (p == null) { showAlert("Eliminar", "Selecciona una persona"); return; }
        try {
            boolean ok = personaDao.delete(p.getId());
            if (ok) {
                onActualizar();
                showAlert("Eliminar", "Eliminado correctamente");
            } else {
                showAlert("Eliminar", "No se pudo eliminar");
            }
        } catch (SQLException e) {
            showAlert("Error BD", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    public void onActualizar() {
        try {
            List<Persona> list = personaDao.findAll();
            personas.setAll(list);
        } catch (SQLException e) {
            showAlert("Error BD", e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}