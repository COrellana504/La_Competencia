package com.lacompetencia.trackbit.dao;

import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Equipo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso JDBC a equipos. */
public final class EquipoDao {
    public List<Equipo> listar() {
        var result = new ArrayList<Equipo>();
        try (Connection c = Database.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT * FROM equipo ORDER BY id_equipo");
             ResultSet r = p.executeQuery()) {
            while (r.next()) result.add(map(r));
        } catch (SQLException ex) { throw new IllegalStateException("Error al consultar equipos", ex); }
        return result;
    }

    public void insertar(Equipo e) {
        String sql = "INSERT INTO equipo(numero_serie,tipo,marca,modelo,ubicacion,estado,fecha_alta,fecha_baja,procesador,memoria_ram,almacenamiento) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            bind(p,e); p.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("unique")) throw new IllegalArgumentException("El número de serie ya existe");
            throw new IllegalStateException("Error al guardar el equipo", ex);
        }
    }

    public void actualizar(Equipo e) {
        String sql = "UPDATE equipo SET numero_serie=?,tipo=?,marca=?,modelo=?,ubicacion=?,estado=?,fecha_baja=?,procesador=?,memoria_ram=?,almacenamiento=? WHERE id_equipo=?";
        try (Connection c = Database.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1,e.numeroSerie()); p.setString(2,e.tipo()); p.setString(3,e.marca()); p.setString(4,e.modelo());
            p.setString(5,e.ubicacion()); p.setString(6,e.estado()); p.setString(7,e.fechaBaja());
            p.setString(8,e.procesador()); p.setString(9,e.memoriaRam()); p.setString(10,e.almacenamiento()); p.setInt(11,e.id());
            p.executeUpdate();
        } catch (SQLException ex) { throw new IllegalStateException("Error al actualizar el equipo", ex); }
    }

    private void bind(PreparedStatement p, Equipo e) throws SQLException {
        p.setString(1,e.numeroSerie()); p.setString(2,e.tipo()); p.setString(3,e.marca()); p.setString(4,e.modelo());
        p.setString(5,e.ubicacion()); p.setString(6,e.estado()); p.setString(7,e.fechaAlta()); p.setString(8,e.fechaBaja());
        p.setString(9,e.procesador()); p.setString(10,e.memoriaRam()); p.setString(11,e.almacenamiento());
    }

    private Equipo map(ResultSet r) throws SQLException {
        return new Equipo(r.getInt("id_equipo"),r.getString("numero_serie"),r.getString("tipo"),r.getString("marca"),
                r.getString("modelo"),r.getString("ubicacion"),r.getString("estado"),r.getString("fecha_alta"),
                r.getString("fecha_baja"),r.getString("procesador"),r.getString("memoria_ram"),r.getString("almacenamiento"));
    }
}
