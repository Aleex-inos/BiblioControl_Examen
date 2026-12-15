package cl.duoc.BiblioControl.Dao;

import cl.duoc.BiblioControl.Modelo.Comic;
import cl.duoc.BiblioControl.Modelo.Libro;
import cl.duoc.BiblioControl.Conexion.ConexionBD;
import cl.duoc.BiblioControl.Modelo.LibroAcademico;
import cl.duoc.BiblioControl.Modelo.Novela;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAOMySQL implements LibroDAO{

    @Override
    public List<Libro> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT v.id, v.id_tipo, v.titulo," +
                "v.autor, v.cantidad, v.es_coleccionable," +
                "v.esta_descatalogado, v.genero, " +
                "v.edicion_bolsillo, v.tiene_ilustraciones, " +
                "v.area_conocimiento " +
                "FROM libro v " +
                "INNER JOIN tipo_libro t " +
                "ON v.id_tipo = t.id_tipo "  +
                "ORDER BY v.id";

        List<Libro> libros = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                int tipo = rs.getInt("id_tipo");
                Libro libro;
                if(tipo == 1 ){
                    libro = new Comic(
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getInt("cantidad"),
                            rs.getBoolean("es_coleccionable"),
                            rs.getBoolean("esta_descatalogado")
                    );
                }else if(tipo == 2) {
                    libro = new Novela(
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getInt("cantidad"),
                            rs.getString("genero"),
                            rs.getBoolean("edicion_bolsillo"),
                            rs.getBoolean("tiene_ilustraciones")
                    );
                }else if(tipo == 3) {
                    libro = new LibroAcademico(
                            rs.getString("titulo"),
                            rs.getString("autor"),
                            rs.getInt("cantidad"),
                            rs.getString("area_conocimiento")
                    );
                }else {
                    throw new PersistenciaException("Tipo de libro no encontrado: " + tipo);
                }
                libro.setId(rs.getInt("id"));
                libros.add(libro);
            }
            return  libros;

        }catch (SQLException | IllegalArgumentException e){
            throw new PersistenciaException("No fue posible consultar los libros: "
                    + e.getMessage());
        }
    }

    private void cargarParametros(PreparedStatement ps, Libro l) throws SQLException{
        if(l instanceof Comic comic){
            ps.setInt(1, 1);
            ps.setBoolean(5, comic.isEsColeccionable());
            ps.setBoolean(6, comic.isEstaDescatalogado());
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10,Types.VARCHAR);
        }else if (l instanceof Novela novela){
            ps.setInt(1, 2);
            ps.setNull(5, Types.BOOLEAN);
            ps.setNull(6, Types.BOOLEAN);
            ps.setString(7, novela.getGenero());
            ps.setBoolean(8, novela.isEdicionBolsillo());
            ps.setBoolean(9, novela.isTieneIlustraciones());
            ps.setNull(10,Types.VARCHAR);
        } else if (l instanceof LibroAcademico libroAcademico) {
            ps.setInt(1, 3);
            ps.setNull(5, Types.BOOLEAN);
            ps.setNull(6, Types.BOOLEAN);
            ps.setNull(7, Types.VARCHAR);
            ps.setNull(8, Types.BOOLEAN);
            ps.setNull(9, Types.BOOLEAN);
            ps.setString(10, libroAcademico.getAreaConocimiento());
        }else {
            throw new SQLException("Tipo de libro incompatible.");
        }
        ps.setString(2, l.getTitulo());
        ps.setString(3, l.getAutor());
        ps.setInt(4, l.getCantidad());
    }

    @Override
    public void insertar(Libro libro) throws PersistenciaException {
        String sql = "INSERT INTO libro " +
                "(id_tipo, titulo, autor, " +
                "cantidad, es_coleccionable, esta_descatalogado, " +
                "genero, edicion_bolsillo, tiene_ilustraciones, " +
                "area_conocimiento) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            cargarParametros(ps, libro);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()){
                if(claves.next()){
                    libro.setId(claves.getInt(1));
                }
            }
        }catch (SQLException e){
            throw new PersistenciaException("No fue posible insertar el libro: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Libro libro) throws PersistenciaException {
        if(libro.getId() <= 0 ){
            throw new PersistenciaException("Identificador inválido para actualizar");
        }
        String sql = "UPDATE libro SET " +
                "id_tipo=?, titulo=?, autor=?, " +
                "cantidad=?, es_coleccionable=?, esta_descatalogado=?, "+
                "genero=?, edicion_bolsillo=?, tiene_ilustraciones=?," +
                "area_conocimiento=? " +
                "WHERE id=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){
            cargarParametros(ps, libro);
            ps.setInt(11 , libro.getId());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se encontro el libro que desea actualizar.");
            }
        }catch (SQLException e){
            throw new PersistenciaException("No fue posible actualizar el libro: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if(id <= 0){
            throw new PersistenciaException("Identificador inválido para eliminar");
        }
        String sql = "DELETE FROM libro WHERE id=?";
        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)){
            ps.setInt(1, id);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se encontro el libro que desea eliminar.");
            }
        }catch (SQLException e){
            throw  new PersistenciaException("No fue posible eliminar el libro: "
                    + e.getMessage(), e);
        }
    }
}
