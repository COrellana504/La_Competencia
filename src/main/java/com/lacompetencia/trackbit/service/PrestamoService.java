package com.lacompetencia.trackbit.service;

import com.lacompetencia.trackbit.dao.PrestamoDao;
import com.lacompetencia.trackbit.model.Equipo;
import com.lacompetencia.trackbit.model.Prestamo;
import java.time.LocalDate;
import java.util.List;

/** Reglas de negocio de préstamos. */
public final class PrestamoService {
    private final PrestamoDao dao=new PrestamoDao();
    public List<Prestamo> activos(){return dao.activos();}
    public List<Equipo> disponibles(){return dao.equiposDisponibles();}
    public void registrar(int idEquipo,int idPersona,LocalDate salida,LocalDate limite){
        if(idEquipo==0||idPersona==0) throw new IllegalArgumentException("Selecciona una persona y un equipo");
        if(limite.isBefore(salida)) throw new IllegalArgumentException("La fecha de devolución no puede ser anterior a la salida");
        dao.registrar(idEquipo,idPersona,salida.toString(),limite.toString());
    }
}
