package com.lacompetencia.trackbit.db;

import com.lacompetencia.trackbit.security.PasswordHasher;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.stream.Collectors;

/** Crea y prepara la base de datos la primera vez que arranca. */
public final class DatabaseInitializer {
    private DatabaseInitializer() {}

    public static void initialize() {
        Path db = DbLocator.locate();
        if (Files.exists(db)) return;
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(readResource("/com/lacompetencia/trackbit/db/schema.sql"));
                String seed = readResource("/com/lacompetencia/trackbit/db/seed.sql");
                seed = reemplazarFechas(seed);
                seed = seed.replace("{{HASH}}", PasswordHasher.hash("ClavePrueba2026".toCharArray()));
                for (String sql : seed.split(";")) {
                    if (!sql.isBlank()) statement.executeUpdate(sql);
                }
                connection.commit();
            } catch (Exception ex) {
                connection.rollback();
                throw ex;
            }
        } catch (Exception ex) {
            throw new IllegalStateException("No se ha podido preparar la base de datos", ex);
        }
    }

    private static String reemplazarFechas(String seed) {
        LocalDate hoy = LocalDate.now();
        return seed.replace("{{TODAY}}", hoy.toString())
                .replace("{{YESTERDAY}}", hoy.minusDays(1).toString())
                .replace("{{OVERDUE}}", hoy.minusDays(14).toString())
                .replace("{{LIMIT_TODAY}}", hoy.toString())
                .replace("{{LIMIT_WEEK}}", hoy.plusDays(7).toString())
                .replace("{{YESTERDAY}}", hoy.minusDays(1).toString());
    }

    private static String readResource(String path) throws Exception {
        try (var stream = DatabaseInitializer.class.getResourceAsStream(path)) {
            if (stream == null) throw new IllegalStateException("No existe el recurso " + path);
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }
}
