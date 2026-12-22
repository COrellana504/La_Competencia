package com.lacompetencia.trackbit;

import javafx.application.Application;

/** Punto de entrada compatible con el jar JavaFX. */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        Application.launch(TrackBitApp.class, args);
    }
}
