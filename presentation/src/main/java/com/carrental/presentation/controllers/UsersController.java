package com.carrental.presentation.controllers;

import com.carrental.core.domain.User;
import com.carrental.core.domain.enums.UserRole;
import com.carrental.core.services.UserService;
import com.carrental.presentation.session.UserSession;
import com.carrental.presentation.util.AlertHelper;
import com.carrental.presentation.util.DateFormatter;
import com.carrental.presentation.util.DialogGrid;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ResourceBundle;

@Component
public class UsersController implements Initializable {

    @FXML private TableView<User> tblUsers;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colActive;
    @FXML private TableColumn<User, String> colLastLogin;

    private final UserService userService;
    private final UserSession session;
    private final ObservableList<User> users = FXCollections.observableArrayList();

    public UsersController(UserService userService, UserSession session) {
        this.userService = userService;
        this.session = session;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTable();
        loadUsers();
    }

    private void setupTable() {
        colUsername.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUsername()));
        colFullName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFullName()));
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEmail() != null ? d.getValue().getEmail() : "—"));
        colRole.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getRole() != null ? d.getValue().getRole().getDisplayName() : ""));
        colActive.setCellValueFactory(d -> new SimpleStringProperty(
                Boolean.TRUE.equals(d.getValue().getActive()) ? "Activo" : "Deshabilitado"));
        colLastLogin.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getLastLoginAt() != null ? DateFormatter.formatDate(d.getValue().getLastLoginAt()) : "—"));

        colActive.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("Activo".equals(item)
                        ? "-fx-text-fill: #1a7f37; -fx-font-weight: bold;"
                        : "-fx-text-fill: #cf222e; -fx-font-weight: bold;");
            }
        });

        tblUsers.setPlaceholder(new Label("No hay usuarios."));
        tblUsers.setItems(users);
    }

    @FXML
    public void loadUsers() {
        users.setAll(userService.findAll());
    }

    @FXML
    private void onAddUser() {
        showUserDialog(null);
    }

    @FXML
    private void onEditUser() {
        User u = tblUsers.getSelectionModel().getSelectedItem();
        if (u == null) { AlertHelper.showInfo("Sin selección", "Selecciona un usuario."); return; }
        showUserDialog(u);
    }

    @FXML
    private void onChangePassword() {
        User u = tblUsers.getSelectionModel().getSelectedItem();
        if (u == null) { AlertHelper.showInfo("Sin selección", "Selecciona un usuario."); return; }

        Dialog<String> d = new Dialog<>();
        d.setTitle("Cambiar Contraseña");
        d.setHeaderText("Nueva contraseña para " + u.getUsername());
        ButtonType ok = new ButtonType("Cambiar", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(ok, ButtonType.CANCEL);

        GridPane g = DialogGrid.create();
        PasswordField pf1 = new PasswordField();
        PasswordField pf2 = new PasswordField();
        g.add(new Label("Contraseña:"),  0, 0); g.add(pf1, 1, 0);
        g.add(new Label("Confirmar:"),   0, 1); g.add(pf2, 1, 1);
        d.getDialogPane().setContent(g);

        d.setResultConverter(b -> {
            if (b != ok) return null;
            if (!pf1.getText().equals(pf2.getText())) {
                AlertHelper.showError("Error", "Las contraseñas no coinciden.");
                return null;
            }
            return pf1.getText();
        });

        d.showAndWait().ifPresent(pwd -> {
            try {
                userService.changePassword(u.getId(), pwd);
                AlertHelper.showInfo("Hecho", "Contraseña actualizada.");
            } catch (Exception ex) { AlertHelper.showError("Error", ex.getMessage()); }
        });
    }

    @FXML
    private void onToggleActive() {
        User u = tblUsers.getSelectionModel().getSelectedItem();
        if (u == null) { AlertHelper.showInfo("Sin selección", "Selecciona un usuario."); return; }
        if (session.getCurrentUser() != null && session.getCurrentUser().getId().equals(u.getId())) {
            AlertHelper.showError("No permitido", "No puedes deshabilitar tu propia cuenta.");
            return;
        }
        try {
            userService.setActive(u.getId(), !Boolean.TRUE.equals(u.getActive()));
            loadUsers();
        } catch (Exception ex) { AlertHelper.showError("Error", ex.getMessage()); }
    }

    @FXML
    private void onDeleteUser() {
        User u = tblUsers.getSelectionModel().getSelectedItem();
        if (u == null) { AlertHelper.showInfo("Sin selección", "Selecciona un usuario."); return; }
        if (session.getCurrentUser() != null && session.getCurrentUser().getId().equals(u.getId())) {
            AlertHelper.showError("No permitido", "No puedes eliminar tu propia cuenta.");
            return;
        }
        if (AlertHelper.showConfirm("Eliminar Usuario",
                "¿Eliminar al usuario " + u.getUsername() + "? Esta acción no se puede deshacer.")) {
            try {
                userService.deleteUser(u.getId());
                loadUsers();
            } catch (Exception ex) { AlertHelper.showError("Error", ex.getMessage()); }
        }
    }

    private void showUserDialog(User user) {
        boolean isNew = user == null;
        Dialog<User> d = new Dialog<>();
        d.setTitle(isNew ? "Nuevo Usuario" : "Editar Usuario");

        ButtonType save = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        GridPane g = DialogGrid.create();
        TextField txtUsername = new TextField(isNew ? "" : user.getUsername());
        TextField txtFullName = new TextField(isNew ? "" : user.getFullName());
        TextField txtEmail    = new TextField(isNew || user.getEmail() == null ? "" : user.getEmail());
        ComboBox<UserRole> cmbRole = new ComboBox<>(FXCollections.observableArrayList(UserRole.values()));
        cmbRole.setValue(isNew ? UserRole.AGENT : user.getRole());
        PasswordField pwd = new PasswordField();
        pwd.setPromptText(isNew ? "mínimo 6 caracteres" : "(dejar vacío para mantener)");

        if (!isNew) txtUsername.setDisable(true);

        int row = 0;
        g.add(new Label("Usuario:"),         0, row); g.add(txtUsername, 1, row++);
        g.add(new Label("Nombre Completo:"), 0, row); g.add(txtFullName, 1, row++);
        g.add(new Label("Email:"),           0, row); g.add(txtEmail,    1, row++);
        g.add(new Label("Rol:"),             0, row); g.add(cmbRole,     1, row++);
        if (isNew) {
            g.add(new Label("Contraseña:"),  0, row); g.add(pwd,         1, row);
        }

        d.getDialogPane().setContent(g);
        d.getDialogPane().setPrefWidth(500);

        com.carrental.presentation.util.SaveButtonGuard.install(d, save, () -> {
            java.util.List<String> errs = new java.util.ArrayList<>();
            if (isNew && txtUsername.getText().trim().length() < 3)
                errs.add("El nombre de usuario debe tener al menos 3 caracteres.");
            if (txtFullName.getText().trim().isEmpty())
                errs.add("El nombre completo es obligatorio.");
            if (!txtEmail.getText().trim().isEmpty()
                    && !txtEmail.getText().matches("^[\\w.!#$%&'*+/=?^_`{|}~-]+@[\\w-]+(?:\\.[\\w-]+)+$"))
                errs.add("El email no tiene un formato válido.");
            if (cmbRole.getValue() == null) errs.add("Selecciona un rol.");
            if (isNew && pwd.getText().length() < 6)
                errs.add("La contraseña debe tener al menos 6 caracteres.");
            return errs;
        });

        d.setResultConverter(btn -> {
            if (btn != save) return null;
            try {
                if (isNew) {
                    return userService.createUser(
                            txtUsername.getText().trim(),
                            pwd.getText(),
                            txtFullName.getText().trim(),
                            txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim(),
                            cmbRole.getValue());
                } else {
                    user.setFullName(txtFullName.getText().trim());
                    user.setEmail(txtEmail.getText().trim().isEmpty() ? null : txtEmail.getText().trim());
                    user.setRole(cmbRole.getValue());
                    return userService.updateUser(user);
                }
            } catch (Exception ex) {
                AlertHelper.showError("Error al guardar", ex.getMessage());
                return null;
            }
        });

        d.showAndWait().ifPresent(u -> loadUsers());
    }
}
