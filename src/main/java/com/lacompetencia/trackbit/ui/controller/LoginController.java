package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.service.AuthService;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

/** Controlador de la pantalla de acceso. */
public final class LoginController {
    @FXML private TextField usuario;
    @FXML private PasswordField password;
    @FXML private TextField passwordVisible;
    @FXML private HBox passwordBox;
    @FXML private Button eye;
    @FXML private Label errorUsuario;
    @FXML private Label errorPassword;
    @FXML private Label errorGeneral;

    @FXML
    private void initialize(){
        passwordVisible.textProperty().bindBidirectional(password.textProperty());
        passwordVisible.setVisible(false);passwordVisible.setManaged(false);
        eye.setText("Ver");
    }

    @FXML
    private void iniciarSesion(){
        errorUsuario.setText(usuario.getText().isBlank()?"Escribe tu usuario":"");
        errorPassword.setText(password.getText().isBlank()?"Escribe tu contraseña":"");
        errorGeneral.setText("");
        if(usuario.getText().isBlank()||password.getText().isBlank())return;
        var usuarioAutenticado=new AuthService().login(usuario.getText().trim(),password.getText().toCharArray());
        if(usuarioAutenticado.isEmpty()){
            errorGeneral.setText("Usuario o contraseña incorrectos");
            password.clear();password.requestFocus();return;
        }
        Session.set(usuarioAutenticado.get());Navigator.go(Screen.INVENTARIO);
    }

    @FXML
    private void mostrarOcultar(){
        boolean visible=!passwordVisible.isVisible();
        passwordVisible.setVisible(visible);passwordVisible.setManaged(visible);
        password.setVisible(!visible);password.setManaged(!visible);
        eye.setText(visible?"Ocultar":"Ver");
        (visible?passwordVisible:password).requestFocus();
    }
}
