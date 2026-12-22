package com.lacompetencia.trackbit.ui.controller;

import com.lacompetencia.trackbit.ui.nav.Screen;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

/** Inicializa la vista de incidencias. */
public final class IncidenciasController {
    @FXML private StackPane root;

    @FXML
    private void initialize() {
        root.getChildren().setAll(ScreenFactory.create(Screen.INCIDENCIAS));
    }
}
