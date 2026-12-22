package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.security.Session;
import com.lacompetencia.trackbit.service.AuthService;
import com.lacompetencia.trackbit.ui.component.MaterialSymbols;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

/** Controlador de la pantalla de acceso. */
public final class LoginController {
    @FXML private TextField usuario;
    @FXML private PasswordField password;
    @FXML private TextField passwordVisible;
    @FXML private HBox userBox;
    @FXML private HBox passwordBox;
    @FXML private HBox loginFootnote;
    @FXML private StackPane loginLockTile;
    @FXML private Button eye;
    @FXML private Button loginButton;
    @FXML private Label errorUsuario;
    @FXML private Label errorPassword;
    @FXML private Label errorGeneral;

    @FXML
    private void initialize(){
        passwordVisible.textProperty().bindBidirectional(password.textProperty());
        passwordVisible.setVisible(false);passwordVisible.setManaged(false);
        loginLockTile.getChildren().setAll(MaterialSymbols.icon("lock"));
        userBox.getChildren().add(0,smallIcon("person"));
        passwordBox.getChildren().add(0,smallIcon("lock"));
        loginFootnote.getChildren().add(0,smallIcon("shield"));
        watchFocus(userBox,usuario);
        watchFocus(passwordBox,password);
        watchFocus(passwordBox,passwordVisible);
        eye.setText("Ver");
        MaterialSymbols.setGraphic(eye,"visibility","Mostrar contraseña");
        MaterialSymbols.setGraphic(loginButton,"arrow_forward","Iniciar sesión");
        loginButton.setContentDisplay(ContentDisplay.RIGHT);
        MaterialSymbols.setGraphic(errorGeneral,"warning","Error de acceso");
        errorGeneral.setVisible(false);errorGeneral.setManaged(false);
    }

    @FXML
    private void iniciarSesion(){
        errorUsuario.setText(usuario.getText().isBlank()?"Escribe tu usuario":"");
        errorPassword.setText(password.getText().isBlank()?"Escribe tu contraseña":"");
        errorGeneral.setText("");
        errorGeneral.setVisible(false);errorGeneral.setManaged(false);
        if(usuario.getText().isBlank()||password.getText().isBlank())return;
        var usuarioAutenticado=new AuthService().login(usuario.getText().trim(),password.getText().toCharArray());
        if(usuarioAutenticado.isEmpty()){
            errorGeneral.setText("Usuario o contraseña incorrectos");
            errorGeneral.setAccessibleText("Usuario o contraseña incorrectos");
            errorGeneral.setVisible(true);errorGeneral.setManaged(true);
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
        MaterialSymbols.setGraphic(eye,visible?"visibility_off":"visibility",visible?"Ocultar contraseña":"Mostrar contraseña");
        (visible?passwordVisible:password).requestFocus();
    }

    private static Label smallIcon(String name){
        Label icon=MaterialSymbols.icon(name);
        icon.getStyleClass().add("material-symbol-small");
        return icon;
    }

    private static void watchFocus(HBox fieldBox,Node field){
        field.focusedProperty().addListener((observable,wasFocused,isFocused)->{
            fieldBox.getStyleClass().remove("focused");
            if(isFocused)fieldBox.getStyleClass().add("focused");
        });
    }
}
