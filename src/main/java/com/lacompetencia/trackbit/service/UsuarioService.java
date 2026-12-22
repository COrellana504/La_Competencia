package com.lacompetencia.trackbit.service;

import com.lacompetencia.trackbit.dao.UsuarioDao;
import com.lacompetencia.trackbit.model.Arrendatario;
import java.util.List;

/** Reglas de negocio del directorio. */
public final class UsuarioService {
    private final UsuarioDao dao=new UsuarioDao();
    public List<Arrendatario> listar(){return dao.listar();}
    public Arrendatario buscarCorreo(String correo){return dao.buscarCorreo(correo);}
    public void guardar(Arrendatario persona,String departamento,String grupo,boolean nuevo){
        if(persona.nombre().isBlank()) throw new IllegalArgumentException("Falta indicar el nombre");
        if(!persona.correo().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("El correo no tiene un formato válido");
        if("Profesor".equals(persona.perfil())&&departamento.isBlank()) throw new IllegalArgumentException("Falta indicar el departamento");
        if("Alumno".equals(persona.perfil())&&grupo.isBlank()) throw new IllegalArgumentException("Falta indicar el curso y el grupo");
        dao.guardar(persona,departamento,grupo,nuevo);
    }
}
