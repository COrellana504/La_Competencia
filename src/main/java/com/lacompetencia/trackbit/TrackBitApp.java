package com.lacompetencia.trackbit;

import com.lacompetencia.trackbit.db.DatabaseInitializer;
import com.lacompetencia.trackbit.ui.nav.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

/** Aplicación principal de TrackBit. */
public final class TrackBitApp extends Application {
    @Override
    public void start(Stage stage) {
        DatabaseInitializer.initialize();
        Navigator.install(stage);
        Navigator.go(com.lacompetencia.trackbit.ui.nav.Screen.ACCESO);
    }
}
