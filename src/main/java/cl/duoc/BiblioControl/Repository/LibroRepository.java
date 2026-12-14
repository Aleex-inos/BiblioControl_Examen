package cl.duoc.BiblioControl.Repository;

import cl.duoc.BiblioControl.Dao.LibroDAO;
import cl.duoc.BiblioControl.Dao.LibroDAOMySQL;
import cl.duoc.BiblioControl.Dao.PersistenciaException;
import cl.duoc.BiblioControl.Modelo.Libro;

import java.util.List;

public class LibroRepository {

    private final LibroDAO dao = new LibroDAOMySQL();

    public List<Libro> obtenerTodos()
        throws PersistenciaException{

        return dao.obtenerTodos();


    }

    public void insertar(Libro libro) throws PersistenciaException{

        dao.insertar(libro);
    }

    public void actualizar(Libro libro) throws PersistenciaException{

        dao.actualizar(libro);
    }

    public void eliminar(int id) throws PersistenciaException{

        dao.eliminar(id);
    }
}


