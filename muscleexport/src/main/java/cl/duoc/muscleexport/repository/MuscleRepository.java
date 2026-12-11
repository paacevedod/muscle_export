package cl.duoc.muscleexport.repository;

import cl.duoc.muscleexport.model.Cliente;
import cl.duoc.muscleexport.model.Maquina;
import cl.duoc.muscleexport.model.MaquinaCardio;
import cl.duoc.muscleexport.model.MaquinaFuerza;
import cl.duoc.muscleexport.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class MuscleRepository {
    private Connection coneLocal;

    public MuscleRepository() {
    }

    //CRUD:
    public boolean agregarMaquina(Maquina m) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         INSERT INTO maquina(codigo,modelo,precio_base,fecha_envio,estado,tipo,codigo_cliente,velocidad_maxima,tipo_pantalla,peso_carga_max,zona_muscular)
                         VALUES(?,?,?,?,?,?,?,?,?,?,?)
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, m.getCodigo());
            ps.setString(2, m.getModelo());
            ps.setInt(3, m.getPrecioBase());
            ps.setDate(4, Date.valueOf(m.getFechaEnvio()));
            ps.setString(5, m.getEstado());
            if (m instanceof MaquinaCardio mc) {
                ps.setString(6, "CARDIO");
                ps.setString(7, m.getCliente().getCodigoCliente());
                ps.setInt(8, mc.getVelocidadMaxima());
                ps.setString(9, mc.getTipoPantalla());
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
            } else if (m instanceof MaquinaFuerza mf) {
                ps.setString(6, "FUERZA");
                ps.setString(7, m.getCliente().getCodigoCliente());
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setInt(10, mf.getPesoCargaMax());
                ps.setString(11, mf.getZonaMuscular());
            }
            int i = ps.executeUpdate();
            if (i == 1) {
                resp = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return resp;
    }

    public boolean modificarMaquina(Maquina m) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         UPDATE maquina
                         SET modelo=?, precio_base=?, fecha_envio=?, estado=?, tipo=?, codigo_cliente=?, velocidad_maxima=?, tipo_pantalla=?, peso_carga_max=?, zona_muscular=?
                         WHERE codigo=?
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, m.getModelo());
            ps.setInt(2, m.getPrecioBase());
            ps.setDate(3, Date.valueOf(m.getFechaEnvio()));
            ps.setString(4, m.getEstado());
            if (m instanceof MaquinaCardio mc) {
                ps.setString(5, "CARDIO");
                ps.setString(6, m.getCliente().getCodigoCliente());
                ps.setInt(7, mc.getVelocidadMaxima());
                ps.setString(8, mc.getTipoPantalla());
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
            } else if (m instanceof MaquinaFuerza mf) {
                ps.setString(5, "FUERZA");
                ps.setString(6, m.getCliente().getCodigoCliente());
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setInt(9, mf.getPesoCargaMax());
                ps.setString(10, mf.getZonaMuscular());
            }
            ps.setString(11, m.getCodigo());
            int i = ps.executeUpdate();
            if (i == 1) {
                resp = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return resp;
    }

    public boolean eliminarMaquina(String codigo) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = """
                         DELETE FROM maquina
                         WHERE codigo=?
                         """;
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo);
            int i = ps.executeUpdate();
            if (i == 1) {
                resp = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return resp;
    }

    public ArrayList<Maquina> obtenerMaquinas() throws SQLException {
        ArrayList<Maquina> maquinas = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM maquina";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Maquina m;
                String codigo = rs.getString(1);
                String modelo = rs.getString(2);
                int precio_base = rs.getInt(3);
                LocalDate fecha_envio = rs.getDate(4).toLocalDate();
                String estado = rs.getString(5);
                String tipo = rs.getString(6);
                String codigo_cliente = rs.getString(7);

                Cliente cli = obtenerCliente(codigo_cliente);

                if (tipo.equals("CARDIO")) {
                    int velocidad_maxima = rs.getInt(8);
                    String tipo_pantalla = rs.getString(9);
                    m = new MaquinaCardio(codigo, modelo, precio_base, fecha_envio, estado, cli, velocidad_maxima, tipo_pantalla);
                } else {
                    int peso_carga_max = rs.getInt(10);
                    String zona_muscular = rs.getString(11);
                    m = new MaquinaFuerza(codigo, modelo, precio_base, fecha_envio, estado, cli, peso_carga_max, zona_muscular);
                }
                maquinas.add(m);
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return maquinas;
    }

    public Maquina obtenerMaquina(String codigo) throws SQLException {
        Maquina m = null;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM maquina WHERE codigo=?";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String modelo = rs.getString(2);
                int precio_base = rs.getInt(3);
                LocalDate fecha_envio = rs.getDate(4).toLocalDate();
                String estado = rs.getString(5);
                String tipo = rs.getString(6);
                String codigo_cliente = rs.getString(7);

                Cliente cli = obtenerCliente(codigo_cliente);

                if (tipo.equals("CARDIO")) {
                    int velocidad_maxima = rs.getInt(8);
                    String tipo_pantalla = rs.getString(9);
                    m = new MaquinaCardio(codigo, modelo, precio_base, fecha_envio, estado, cli, velocidad_maxima, tipo_pantalla);
                } else {
                    int peso_carga_max = rs.getInt(10);
                    String zona_muscular = rs.getString(11);
                    m = new MaquinaFuerza(codigo, modelo, precio_base, fecha_envio, estado, cli, peso_carga_max, zona_muscular);
                }
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return m;
    }

    public boolean agregarCliente(Cliente c) throws SQLException {
        boolean resp = false;
        try {
            coneLocal = new Conexion().getCone();
            String sql = "INSERT INTO cliente(codigo_cliente, nombre_empresa, pais) VALUES(?,?,?)";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ps.setString(1, c.getCodigoCliente());
            ps.setString(2, c.getNombreEmpresa());
            ps.setString(3, c.getPais());
            int i = ps.executeUpdate();
            if (i == 1) {
                resp = true;
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return resp;
    }

    public ArrayList<Cliente> obtenerClientes() throws SQLException {
        ArrayList<Cliente> clientes = new ArrayList<>();
        try {
            coneLocal = new Conexion().getCone();
            String sql = "SELECT * FROM cliente";
            PreparedStatement ps = coneLocal.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String codigo_cliente = rs.getString(1);
                String nombre_empresa = rs.getString(2);
                String pais = rs.getString(3);
                Cliente c = new Cliente(codigo_cliente, nombre_empresa, pais);
                clientes.add(c);
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            coneLocal.close();
        }
        return clientes;
    }

    public Cliente obtenerCliente(String codigoCliente) throws SQLException {
        Cliente c = null;
        Connection coneAux = null;
        try {
            coneAux = new Conexion().getCone();
            String sql = "SELECT * FROM cliente WHERE codigo_cliente=?";
            PreparedStatement ps = coneAux.prepareStatement(sql);
            ps.setString(1, codigoCliente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String nombre_empresa = rs.getString(2);
                String pais = rs.getString(3);
                c = new Cliente(codigoCliente, nombre_empresa, pais);
            }
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        } finally {
            if (coneAux != null) coneAux.close();
        }
        return c;
    }
}
