package com.lacompetencia.trackbit.service;

import com.lacompetencia.trackbit.dao.IncidenciaDao;
import com.lacompetencia.trackbit.model.Incidencia;
import java.util.List;

/** Reglas de solo lectura de incidencias en la versión actual. */
public final class IncidenciaService {
    private final IncidenciaDao dao=new IncidenciaDao();
    public List<Incidencia> listar(){return dao.listar();}
}
