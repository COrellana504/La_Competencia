package com.lacompetencia.trackbit.security;

import com.lacompetencia.trackbit.model.Usuario;

/** Sesión única del usuario autenticado. */
public final class Session {
    private static Usuario usuario;
    private Session() {}

    public static void set(Usuario value) { usuario = value; }
    public static Usuario get() { return usuario; }
    public static boolean isAuthenticated() { return usuario != null; }
    public static void clear() { usuario = null; }
}
