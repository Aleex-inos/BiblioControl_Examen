package cl.duoc.BiblioControl.Dao;

import cl.duoc.BiblioControl.Modelo.Libro;

import java.util.List;

public interface LibroDAO {

    List<Libro> obtenerTodos() throws PersistenciaException;

    void insertar(Libro libro) throws PersistenciaException;

    void actualizar(Libro libro) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
