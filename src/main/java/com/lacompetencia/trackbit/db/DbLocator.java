package com.lacompetencia.trackbit.db;

import java.nio.file.Files;
import java.nio.file.Path;

/** Localiza la base de datos siguiendo las reglas de despliegue. */
public final class DbLocator {
    private DbLocator() {}

    public static Path locate() {
        String propiedad = System.getProperty("trackbit.db");
        if (propiedad != null && !propiedad.isBlank()) return Path.of(propiedad);
        try {
            Path jar = Path.of(DbLocator.class.getProtectionDomain().getCodeSource().getLocation().toURI()).toAbsolutePath();
            Path juntoAlJar = jar.getParent() == null ? Path.of("trackbit.db") : jar.getParent().resolve("trackbit.db");
            if (Files.isDirectory(juntoAlJar.getParent())) return juntoAlJar;
        } catch (Exception ignored) { }
        return Path.of(System.getProperty("user.dir"), "trackbit.db").toAbsolutePath();
    }
}
