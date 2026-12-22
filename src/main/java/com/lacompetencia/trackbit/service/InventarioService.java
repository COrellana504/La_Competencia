package com.lacompetencia.trackbit.service;

import com.lacompetencia.trackbit.dao.EquipoDao;
import com.lacompetencia.trackbit.db.Database;
import com.lacompetencia.trackbit.model.Equipo;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;

/** Reglas de negocio del inventario. */
public final class InventarioService {
    private final EquipoDao dao = new EquipoDao();

    public List<Equipo> listar() { return dao.listar(); }

    public void guardar(Equipo equipo) {
        if (equipo.numeroSerie().isBlank() || equipo.marca().isBlank() || equipo.modelo().isBlank() || equipo.ubicacion().isBlank())
            throw new IllegalArgumentException("Faltan datos obligatorios del equipo");
        Equipo normalizado = normalizar(equipo);
        if (equipo.id() == 0) dao.insertar(normalizado); else dao.actualizar(normalizado);
    }

    public void darDeBaja(Equipo equipo) {
        if (tienePrestamoActivo(equipo.id())) throw new IllegalArgumentException("Devuelve el equipo antes de darlo de baja");
        Equipo baja = new Equipo(equipo.id(),equipo.numeroSerie(),equipo.tipo(),equipo.marca(),equipo.modelo(),
                equipo.ubicacion(),"De Baja",equipo.fechaAlta(), LocalDate.now().toString(),
                equipo.procesador(),equipo.memoriaRam(),equipo.almacenamiento());
        dao.actualizar(baja);
    }

    private Equipo normalizar(Equipo e) {
        if ("De Baja".equals(e.estado()) && e.fechaBaja() == null)
            throw new IllegalArgumentException("La fecha de baja es obligatoria");
        if (!e.tipo().equals("PC") && !e.tipo().equals("Portátil"))
            return new Equipo(e.id(),e.numeroSerie(),e.tipo(),e.marca(),e.modelo(),e.ubicacion(),e.estado(),e.fechaAlta(),e.fechaBaja(),null,null,null);
        return e;
    }

    private boolean tienePrestamoActivo(int idEquipo) {
        try (var c = Database.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT 1 FROM prestamo WHERE id_equipo=? AND fecha_devolucion IS NULL")) {
            p.setInt(1,idEquipo);
            try (var r = p.executeQuery()) { return r.next(); }
        } catch (Exception ex) { throw new IllegalStateException("No se ha podido comprobar el préstamo", ex); }
    }
}
