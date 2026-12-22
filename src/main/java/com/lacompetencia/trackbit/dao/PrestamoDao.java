package com.lacompetencia.trackbit.dao;

import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Equipo;
import com.lacompetencia.trackbit.model.Prestamo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso JDBC a préstamos. */
public final class PrestamoDao {
    public List<Prestamo> activos(){
        var prestamos=new ArrayList<Prestamo>();
        String sql="SELECT p.*,a.nombre,CASE WHEN pr.id_arrendatario IS NOT NULL THEN pr.departamento ELSE al.grupo END perfil,"
                +"e.tipo||' '||e.marca||' '||e.modelo equipo,e.modelo "
                +"FROM prestamo p JOIN arrendatario a ON a.id_arrendatario=p.id_arrendatario "
                +"LEFT JOIN profesor pr ON pr.id_arrendatario=a.id_arrendatario "
                +"LEFT JOIN alumno al ON al.id_arrendatario=a.id_arrendatario "
                +"JOIN equipo e ON e.id_equipo=p.id_equipo "
                +"WHERE p.fecha_devolucion IS NULL ORDER BY p.id_prestamo DESC";
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet r=ps.executeQuery()){
            while(r.next()) prestamos.add(new Prestamo(r.getInt("id_prestamo"),r.getInt("id_equipo"),r.getInt("id_arrendatario"),
                    r.getString("nombre"),r.getString("perfil"),"EQ-"+String.format("%03d",r.getInt("id_equipo")),r.getString("modelo"),
                    r.getString("fecha_prestamo"),r.getString("fecha_limite"),r.getString("fecha_devolucion")));
        }catch(SQLException ex){throw new IllegalStateException("Error al consultar préstamos",ex);}
        return prestamos;
    }

    public List<Equipo> equiposDisponibles(){
        var equipos=new ArrayList<Equipo>();
        String sql="SELECT * FROM equipo WHERE estado='Disponible' AND tipo IN ('Portátil','Tablet') ORDER BY id_equipo";
        try(Connection c=Database.getConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet r=ps.executeQuery()){
            while(r.next())equipos.add(new Equipo(r.getInt("id_equipo"),r.getString("numero_serie"),r.getString("tipo"),r.getString("marca"),r.getString("modelo"),r.getString("ubicacion"),r.getString("estado"),r.getString("fecha_alta"),r.getString("fecha_baja"),r.getString("procesador"),r.getString("memoria_ram"),r.getString("almacenamiento")));
        }catch(SQLException ex){throw new IllegalStateException("Error al consultar equipos disponibles",ex);}
        return equipos;
    }

    public void registrar(int idEquipo,int idPersona,String salida,String limite){
        try(Connection c=Database.getConnection()){
            c.setAutoCommit(false);
            try(PreparedStatement check=c.prepareStatement("SELECT estado,tipo FROM equipo WHERE id_equipo=?")){
                check.setInt(1,idEquipo);try(ResultSet r=check.executeQuery()){if(!r.next()||!"Disponible".equals(r.getString("estado"))||(!"Portátil".equals(r.getString("tipo"))&&!"Tablet".equals(r.getString("tipo"))))throw new IllegalArgumentException("El equipo no está disponible");}
            }
            try(PreparedStatement p=c.prepareStatement("INSERT INTO prestamo(id_equipo,id_arrendatario,fecha_prestamo,fecha_limite,fecha_devolucion) VALUES(?,?,?,?,NULL)")){
                p.setInt(1,idEquipo);p.setInt(2,idPersona);p.setString(3,salida);p.setString(4,limite);p.executeUpdate();
            }
            try(PreparedStatement p=c.prepareStatement("UPDATE equipo SET estado='Prestado' WHERE id_equipo=?")){p.setInt(1,idEquipo);p.executeUpdate();}
            c.commit();
        }catch(IllegalArgumentException ex){throw ex;}catch(SQLException ex){throw new IllegalStateException("Error al registrar el préstamo",ex);}
    }
}
