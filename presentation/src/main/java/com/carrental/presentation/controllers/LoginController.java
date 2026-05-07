package com.carrental.presentation.controllers;

import com.carrental.core.domain.User;
import com.carrental.core.security.AuthenticationException;
import com.carrental.core.services.AuthService;
import com.carrental.presentation.session.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnLogin;

    private final AuthService authService;
    private final UserSession userSession;

    public LoginController(AuthService authService, UserSession userSession) {
        this.authService = authService;
        this.userSession = userSession;
    }

    @FXML
    private void onLogin() {
        hideError();
        btnLogin.setDisable(true);
        try {
            User user = authService.authenticate(
                    txtUsername.getText(),
                    txtPassword.getText());
            userSession.setCurrentUser(user);
            switchToMain();
        } catch (AuthenticationException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Error al iniciar sesión: " + e.getMessage());
        } finally {
            btnLogin.setDisable(false);
        }
    }

    private void switchToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(getClass().getResource("/fxml/main.fxml")));
            loader.setControllerFactory(MainApp.springContext::getBean);
            Parent root = loader.load();

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setMinWidth(1024);
            stage.setMinHeight(700);
            stage.setWidth(1280);
            stage.setHeight(800);
            stage.centerOnScreen();
        } catch (Exception e) {
            showError("No se pudo cargar la aplicación: " + e.getMessage());
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void hideError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
