package com.lacompetencia.trackbit.dao;

import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Incidencia;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Acceso JDBC a incidencias. */
public final class IncidenciaDao {
    public List<Incidencia> listar(){
        var items=new ArrayList<Incidencia>();
        String sql="SELECT i.*,e.marca,e.modelo,e.ubicacion FROM incidencia i "
                +"JOIN equipo e ON e.id_equipo=i.id_equipo ORDER BY i.id_incidencia DESC";
        try(Connection c=Database.getConnection();PreparedStatement p=c.prepareStatement(sql);ResultSet r=p.executeQuery()){
            while(r.next())items.add(new Incidencia(r.getInt("id_incidencia"),r.getInt("id_equipo"),r.getInt("id_arrendatario"),
                    r.getString("descripcion"),r.getString("estado"),r.getString("fecha_apertura"),r.getString("fecha_cierre"),
                    r.getString("solucion"),r.getString("marca")+" "+r.getString("modelo"),r.getString("modelo"),r.getString("ubicacion")));
        }catch(SQLException ex){throw new IllegalStateException("Error al consultar incidencias",ex);}
        return items;
    }

}
