package com.lacompetencia.trackbit.service;

import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Usuario;
import com.lacompetencia.trackbit.security.PasswordHasher;
import java.sql.PreparedStatement;
import java.util.Optional;

/** Servicio de autenticación. */
public final class AuthService {
    public Optional<Usuario> login(String nombre, char[] contrasena) {
        try (var connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id_usuario,nombre,contrasena FROM usuario WHERE nombre=?")) {
            statement.setString(1, nombre);
            try (var result = statement.executeQuery()) {
                if (!result.next()) return Optional.empty();
                String almacenada = result.getString("contrasena");
                if (!PasswordHasher.verify(contrasena, almacenada)) return Optional.empty();
                return Optional.of(new Usuario(result.getInt("id_usuario"), result.getString("nombre")));
            }
        } catch (Exception ex) {
            throw new IllegalStateException("No se ha podido completar la operación.", ex);
        }
    }
}
