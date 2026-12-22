package com.lacompetencia.trackbit.dao;

import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Arrendatario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso JDBC al directorio de personas. */
public final class UsuarioDao {
    public List<Arrendatario> listar() {
        var personas = new ArrayList<Arrendatario>();
        String sql = """
            SELECT a.id_arrendatario,a.correo,a.nombre,
                   CASE WHEN p.id_arrendatario IS NOT NULL THEN 'Profesor' ELSE 'Alumno' END perfil,
                   COALESCE(p.departamento,al.grupo) detalle
            FROM arrendatario a
            LEFT JOIN profesor p ON p.id_arrendatario=a.id_arrendatario
            LEFT JOIN alumno al ON al.id_arrendatario=a.id_arrendatario
            ORDER BY a.nombre""";
        try (Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) personas.add(new Arrendatario(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)));
        } catch(SQLException ex){ throw new IllegalStateException("Error al consultar usuarios",ex); }
        return personas;
    }

    public Arrendatario buscarCorreo(String correo) {
        String sql = """
            SELECT a.id_arrendatario,a.correo,a.nombre,
            CASE WHEN p.id_arrendatario IS NOT NULL THEN 'Profesor' ELSE 'Alumno' END perfil,
            COALESCE(p.departamento,al.grupo) detalle
            FROM arrendatario a LEFT JOIN profesor p ON p.id_arrendatario=a.id_arrendatario
            LEFT JOIN alumno al ON al.id_arrendatario=a.id_arrendatario WHERE a.correo=?""";
        try(Connection c=Database.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,correo);
            try(ResultSet r=p.executeQuery()){ if(r.next()) return new Arrendatario(r.getInt(1),r.getString(2),r.getString(3),r.getString(4),r.getString(5)); }
        }catch(SQLException ex){ throw new IllegalStateException("Error al buscar la persona",ex); }
        return null;
    }

    public void guardar(Arrendatario persona,String departamento,String grupo,boolean nuevo){
        try(Connection c=Database.getConnection()){
            c.setAutoCommit(false);
            int id=persona.id();
            if(nuevo){
                try(PreparedStatement p=c.prepareStatement("INSERT INTO arrendatario(correo,nombre) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)){
                    p.setString(1,persona.correo()); p.setString(2,persona.nombre()); p.executeUpdate();
                    try(ResultSet k=p.getGeneratedKeys()){ if(k.next()) id=k.getInt(1); }
                }
                if("Profesor".equals(persona.perfil())){
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO profesor(id_arrendatario,departamento) VALUES(?,?)")){p.setInt(1,id);p.setString(2,departamento);p.executeUpdate();}
                } else {
                    try(PreparedStatement p=c.prepareStatement("INSERT INTO alumno(id_arrendatario,grupo) VALUES(?,?)")){p.setInt(1,id);p.setString(2,grupo);p.executeUpdate();}
                }
            }else{
                try(PreparedStatement p=c.prepareStatement("UPDATE arrendatario SET correo=?,nombre=? WHERE id_arrendatario=?")){p.setString(1,persona.correo());p.setString(2,persona.nombre());p.setInt(3,id);p.executeUpdate();}
                if("Profesor".equals(persona.perfil())){
                    try(PreparedStatement p=c.prepareStatement("UPDATE profesor SET departamento=? WHERE id_arrendatario=?")){p.setString(1,departamento);p.setInt(2,id);p.executeUpdate();}
                }else{
                    try(PreparedStatement p=c.prepareStatement("UPDATE alumno SET grupo=? WHERE id_arrendatario=?")){p.setString(1,grupo);p.setInt(2,id);p.executeUpdate();}
                }
            }
            c.commit();
        }catch(SQLException ex){
            if(ex.getMessage()!=null&&ex.getMessage().toLowerCase().contains("unique")) throw new IllegalArgumentException("El correo ya está registrado");
            throw new IllegalStateException("Error al guardar la persona",ex);
        }
    }
}
