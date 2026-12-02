package Logica;

import Datos.BaseDatos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Modelo.Mesa;
import Modelo.Plato;
import Modelo.Categoria;
import Modelo.EstadoMesa;
import Modelo.Receta;
import Modelo.Ingrediente;

/**
 *
 * @author Jorge Luis
 */
public class Catalogo {

    //Codigos error MySQL
    private static final int DUPLICADO = 1062;
    private static final int TIENE_DEPENDIENTES = 1451;
    private static final int NO_EXISTE_REFERENCIA = 1452;

    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    //MESAS------------------------------------------------------
    public boolean registrarMesa(Mesa m) {
        if (m.getNumeroMesa() <= 0 || m.getCapacidad() <= 0) {
            ultimoError = "El número y la capacidad de la mesa deben ser mayores a 0";
            return false;
        }
        String sql = "INSERT INTO mesa (numero_mesa, capacidad, estado) VALUES (?, ?, 'DISPONIBLE')";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, m.getNumeroMesa());
            ps.setInt(2, m.getCapacidad());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe la mesa número " + m.getNumeroMesa();
            } else {
                ultimoError = "Error al registrar la mesa: " + e.getMessage();
            }
            return false;
        }
    }

    public boolean modificarMesa(Mesa m) {
        if (m.getCapacidad() <= 0) {
            ultimoError = "La capacidad debe ser mayor a 0";
            return false;
        }
        String sql = "UPDATE mesa SET capacidad = ? WHERE numero_mesa = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, m.getCapacidad());
            ps.setInt(2, m.getNumeroMesa());
            if (ps.executeUpdate() == 0) {
                ultimoError = "No existe la mesa número " + m.getNumeroMesa();
                return false;
            }
            return true;
        } catch (SQLException e) {
            ultimoError = "Error al modificar la mesa: " + e.getMessage();
            return false;
        }
    }

    public Mesa buscarMesa(int numeroMesa) {
        String sql = "SELECT numero_mesa, capacidad, estado FROM mesa WHERE numero_mesa = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return null;
            }
            ps.setInt(1, numeroMesa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Mesa(rs.getInt("numero_mesa"), rs.getInt("capacidad"),
                            EstadoMesa.valueOf(rs.getString("estado")));
                }
                ultimoError = "No existe la mesa número " + numeroMesa;
                return null;
            }
        } catch (SQLException e) {
            ultimoError = "Error al buscar la mesa: " + e.getMessage();
            return null;
        }
    }

    public List<Mesa> listarMesas() {
        List<Mesa> mesas = new ArrayList<>();
        String sql = "SELECT numero_mesa, capacidad, estado FROM mesa ORDER BY numero_mesa";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return mesas;
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mesas.add(new Mesa(rs.getInt("numero_mesa"), rs.getInt("capacidad"),
                            EstadoMesa.valueOf(rs.getString("estado"))));
                }
            }
        } catch (SQLException e) {
            ultimoError = "Error al consultar las mesas: " + e.getMessage();
        }
        return mesas;
    }

    public boolean eliminarMesa(int numeroMesa) {
        String sql = "DELETE FROM mesa WHERE numero_mesa = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, numeroMesa);
            if (ps.executeUpdate() == 0) {
                ultimoError = "No existe la mesa número " + numeroMesa;
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == TIENE_DEPENDIENTES) {
                ultimoError = "No se puede eliminar: la mesa tiene ventas registradas";
            } else {
                ultimoError = "Error al eliminar la mesa: " + e.getMessage();
            }
            return false;
        }
    }

    //CATEGORIAS------------------------------------------------------------------------
    public boolean registrarCategoria(Categoria c) {
        if (estaVacio(c.getNombre())) {
            ultimoError = "El nombre de la categoría es obligatorio";
            return false;
        }
        String sql = "INSERT INTO categoria (nombre) VALUES (?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, c.getNombre().trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe la categoría " + c.getNombre();
            } else {
                ultimoError = "Error al registrar la categoría: " + e.getMessage();
            }
            return false;
        }
    }

    public boolean modificarCategoria(Categoria c) {
        if (estaVacio(c.getNombre())) {
            ultimoError = "El nombre de la categoría es obligatorio";
            return false;
        }
        String sql = "UPDATE categoria SET nombre = ? WHERE id_categoria = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, c.getNombre().trim());
            ps.setInt(2, c.getId());
            if (ps.executeUpdate() == 0) {
                ultimoError = "La categoría no existe";
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe otra categoría llamada " + c.getNombre();
            } else {
                ultimoError = "Error al modificar la categoría: " + e.getMessage();
            }
            return false;
        }
    }

    public boolean eliminarCategoria(int idCategoria) {
        String sql = "DELETE FROM categoria WHERE id_categoria = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, idCategoria);
            if (ps.executeUpdate() == 0) {
                ultimoError = "La categoría no existe";
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == TIENE_DEPENDIENTES) {
                ultimoError = "No se puede eliminar: la categoría tiene platos asociados";
            } else {
                ultimoError = "Error al eliminar la categoría: " + e.getMessage();
            }
            return false;
        }
    }

    public Categoria buscarCategoria(int idCategoria) {
        String sql = "SELECT id_categoria, nombre FROM categoria WHERE id_categoria = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return null;
            }
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Categoria(rs.getInt("id_categoria"), rs.getString("nombre"));
                }
                ultimoError = "La categoría no existe";
                return null;
            }
        } catch (SQLException e) {
            ultimoError = "Error al buscar la categoría: " + e.getMessage();
            return null;
        }
    }

    public List<Categoria> listarCategorias() {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT id_categoria, nombre FROM categoria ORDER BY nombre";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return categorias;
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categorias.add(new Categoria(rs.getInt("id_categoria"), rs.getString("nombre")));
                }
            }
        } catch (SQLException e) {
            ultimoError = "Error al consultar las categorías: " + e.getMessage();
        }
        return categorias;
    }

    //PLATOS-------------------------------------------------------------------------------
    public boolean registrarPlato(Plato p) {
        if (estaVacio(p.getIdPlato()) || estaVacio(p.getNombre()) || p.getCategoria() == null) {
            ultimoError = "Código, nombre y categoría del plato son obligatorios";
            return false;
        } else if (p.getPrecio() <= 0) {
            ultimoError = "El precio debe ser mayor a 0";
            return false;
        } else if (p.getRecetas().isEmpty()) {
            ultimoError = "El plato debe tener al menos un ingrediente";
            return false;
        }

        String sqlPlato = "INSERT INTO plato (id_plato, id_categoria, nombre, precio, disponible) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlReceta = "INSERT INTO plato_ingrediente (id_plato, id_ingrediente, cantidad_por_plato) "
                + "VALUES (?, ?, ?)";

        Connection con = BaseDatos.conectar();
        if (con == null) {
            ultimoError = "No hay conexión con la base de datos";
            return false;
        }
        try {
            con.setAutoCommit(false);   // inicia la transacción

            try (PreparedStatement ps = con.prepareStatement(sqlPlato)) {
                ps.setString(1, p.getIdPlato().trim());
                ps.setInt(2, p.getCategoria().getId());
                ps.setString(3, p.getNombre().trim());
                ps.setDouble(4, p.getPrecio());
                ps.setBoolean(5, p.isDisponible());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(sqlReceta)) {
                for (Receta r : p.getRecetas()) {
                    ps.setString(1, p.getIdPlato().trim());
                    ps.setInt(2, r.getIngrediente().getIdIngrediente());
                    ps.setDouble(3, r.getCantidadPorPlato());
                    ps.executeUpdate();
                }
            }

            con.commit();               // todo salió bien: se guarda
            return true;
        } catch (SQLException e) {
            deshacer(con);
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ya existe un plato con el código " + p.getIdPlato()
                        + " o un ingrediente repetido en la receta";
            } else if (e.getErrorCode() == NO_EXISTE_REFERENCIA) {
                ultimoError = "Uno de los ingredientes o la categoría no existe";
            } else {
                ultimoError = "Error al registrar el plato: " + e.getMessage();
            }
            return false;
        } finally {
            cerrar(con);
        }
    }

    public boolean modificarPlato(Plato p) {
        if (estaVacio(p.getNombre()) || p.getPrecio() <= 0) {
            ultimoError = "El nombre es obligatorio y el precio debe ser mayor a 0";
            return false;
        }
        String sql = "UPDATE plato SET id_categoria = ?, nombre = ?, precio = ?, disponible = ? WHERE id_plato = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setInt(1, p.getCategoria().getId());
            ps.setString(2, p.getNombre().trim());
            ps.setDouble(3, p.getPrecio());
            ps.setBoolean(4, p.isDisponible());
            ps.setString(5, p.getIdPlato());
            if (ps.executeUpdate() == 0) {
                ultimoError = "No existe el plato con código " + p.getIdPlato();
                return false;
            }
            return true;
        } catch (SQLException e) {
            ultimoError = "Error al modificar el plato: " + e.getMessage();
            return false;
        }
    }

    public Plato buscarPlato(String idPlato) {
        String sql = "SELECT p.id_plato, p.nombre, p.precio, p.disponible, c.id_categoria, c.nombre AS categoria "
                + "FROM plato p JOIN categoria c ON p.id_categoria = c.id_categoria WHERE p.id_plato = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return null;
            }
            ps.setString(1, idPlato);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Categoria cat = new Categoria(rs.getInt("id_categoria"), rs.getString("categoria"));
                    return new Plato(rs.getString("id_plato"), rs.getString("nombre"),
                            rs.getDouble("precio"), cat, rs.getBoolean("disponible"));
                }
                ultimoError = "No existe el plato con código " + idPlato;
                return null;
            }
        } catch (SQLException e) {
            ultimoError = "Error al buscar el plato: " + e.getMessage();
            return null;
        }
    }

    public List<Plato> listarPlatos() {
        List<Plato> platos = new ArrayList<>();
        String sql = "SELECT p.id_plato, p.nombre, p.precio, p.disponible, c.id_categoria, "
                + "c.nombre AS categoria FROM plato p "
                + "JOIN categoria c ON p.id_categoria = c.id_categoria ORDER BY c.nombre, p.nombre";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return platos;
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categoria cat = new Categoria(rs.getInt("id_categoria"), rs.getString("categoria"));
                    platos.add(new Plato(rs.getString("id_plato"), rs.getString("nombre"),
                            rs.getDouble("precio"), cat, rs.getBoolean("disponible")));
                }
            }
        } catch (SQLException e) {
            ultimoError = "Error al consultar los platos: " + e.getMessage();
        }
        return platos;
    }

    public boolean eliminarPlato(String idPlato) {
        String sql = "DELETE FROM plato WHERE id_plato = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, idPlato);
            if (ps.executeUpdate() == 0) {
                ultimoError = "No existe el plato con código " + idPlato;
                return false;
            }
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == TIENE_DEPENDIENTES) {
                ultimoError = "No se puede eliminar: el plato aparece en pedidos registrados";
            } else {
                ultimoError = "Error al eliminar el plato: " + e.getMessage();
            }
            return false;
        }
    }

    //RECETAS----------------------------------------------------------------------------------
    public boolean cargarReceta(Plato p) {
        String sql = "SELECT i.id_ingrediente, i.nombre, i.unidad_medida, i.cantidad_stock, pi.cantidad_por_plato "
                + "FROM plato_ingrediente pi JOIN ingrediente i ON pi.id_ingrediente = i.id_ingrediente "
                + "WHERE pi.id_plato = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, p.getIdPlato());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingrediente ing = new Ingrediente(rs.getInt("id_ingrediente"), rs.getString("nombre"),
                            rs.getString("unidad_medida"), rs.getDouble("cantidad_stock"));
                    p.agregarIngrediente(ing, rs.getDouble("cantidad_por_plato"));
                }
            }
            return true;
        } catch (SQLException e) {
            ultimoError = "Error al cargar la receta: " + e.getMessage();
            return false;
        }
    }

    public boolean agregarIngredienteAPlato(String idPlato, int idIngrediente, double cantidadPorPlato) {
        if (cantidadPorPlato <= 0) {
            ultimoError = "La cantidad debe ser mayor a 0";
            return false;
        }
        String sql = "INSERT INTO plato_ingrediente (id_plato, id_ingrediente, cantidad_por_plato) VALUES (?, ?, ?)";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, idPlato);
            ps.setInt(2, idIngrediente);
            ps.setDouble(3, cantidadPorPlato);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == DUPLICADO) {
                ultimoError = "Ese ingrediente ya está en la receta";
            } else if (e.getErrorCode() == NO_EXISTE_REFERENCIA) {
                ultimoError = "Uno de los ingredientes o la categoría no existe";
            } else {
                ultimoError = "Error al agregar el ingrediente: " + e.getMessage();
            }
            return false;
        }
    }

    public boolean quitarIngredienteDePlato(String idPlato, int idIngrediente) {
        String sql = "DELETE FROM plato_ingrediente WHERE id_plato = ? AND id_ingrediente = ?";
        try (Connection con = BaseDatos.conectar(); PreparedStatement ps = prepararSiHayConexion(con, sql)) {
            if (ps == null) {
                return false;
            }
            ps.setString(1, idPlato);
            ps.setInt(2, idIngrediente);
            if (ps.executeUpdate() == 0) {
                ultimoError = "Ese ingrediente no está en la receta";
                return false;
            }
            return true;
        } catch (SQLException e) {
            ultimoError = "Error al quitar el ingrediente: " + e.getMessage();
            return false;
        }
    }

    //AUXILIARES------------------------------------------------------------------------------------
    private PreparedStatement prepararSiHayConexion(Connection con, String sql) throws SQLException {
        if (con == null) {
            ultimoError = "No hay conexión con la base de datos";
            return null;
        }
        return con.prepareStatement(sql);
    }

    private static boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private static void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            System.out.println("Error al deshacer la transacción: " + e.getMessage());
        }
    }

    private static void cerrar(Connection con) {
        try {
            con.close();
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
