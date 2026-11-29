/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author Danny
 */
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class GestorInserts {
    PackFlow BD = new PackFlow();
    Connection cone = BD.getConnection();
    
    public double cotizarEnvio(String cp, String tipoPaq, double peso, double largo, double ancho, double alto, String manejo, String entrega){
        String sql = "{CALL pa_cotizar_envio(?, ?, ?, ?, ?, ?, ?, ?)}";
        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, cp);
            star.setString(2, tipoPaq);
            star.setDouble(3, peso);
            star.setDouble(4, largo);
            star.setDouble(5, ancho);
            star.setDouble(6, alto);
            star.setString(7, manejo);
            star.setString(8, entrega);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("Total_Cot");
                }
            }
            return -1;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Cotización", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
    }
    
    public boolean registrarIncidencia(String tipo, String descripcion, String guia, int idUsuario, String folioRuta) {
        String sql = "{CALL pa_insert_incidencia(?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, tipo);
            star.setString(2, descripcion);
            star.setString(3, guia);
            star.setInt(4, idUsuario);

            // Si no hay ruta (ej. ocurrió en bodega o mostrador), se envía NULL a MySQL
            if (folioRuta == null || folioRuta.trim().isEmpty()) {
                star.setNull(5, java.sql.Types.VARCHAR);
            } else {
                star.setString(5, folioRuta.trim());
            }

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar el ticket: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    } 
    
    public String registrarEnvioMostrador(
            int idPrecio, double peso, double largo, double ancho, double alto,
            double pesoVol, double valZona, double exceso, double manejo, double total,
            String pinHash, String tipoPaq, String prioridad, String trato, int idUsuario) {

        String sql = "{CALL pa_insetEnvio_Mostrador(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            // Remitente (desde EnvioTemp)
            star.setString(1, EnvioTemp.nomRem);
            star.setString(2, EnvioTemp.dirRem);
            star.setString(3, EnvioTemp.cpRem);
            star.setString(4, EnvioTemp.telfRem);
            star.setString(5, EnvioTemp.correoRem);
            if (EnvioTemp.rfcRem == null) {
                star.setNull(6, java.sql.Types.VARCHAR);
            } else {
                star.setString(6, EnvioTemp.rfcRem);
            }

            // Destinatario (desde EnvioTemp)
            star.setString(7, EnvioTemp.nomDes);
            star.setString(8, EnvioTemp.dirDes);
            star.setString(9, EnvioTemp.cpDes);
            star.setString(10, EnvioTemp.telfDes);
            star.setString(11, EnvioTemp.correoDes);

            // Cotización
            star.setInt(12, idPrecio);
            star.setDouble(13, peso);
            star.setDouble(14, largo);
            star.setDouble(15, ancho);
            star.setDouble(16, alto);
            star.setDouble(17, pesoVol);
            star.setDouble(18, valZona);
            star.setDouble(19, exceso);
            star.setDouble(20, manejo);
            star.setDouble(21, total);

            // Envío (la guía la genera automáticamente tu trigger)
            star.setString(22, pinHash);
            star.setString(23, tipoPaq);
            star.setString(24, prioridad);
            star.setString(25, trato);
            star.setInt(26, idUsuario);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Guia_Env");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar el envío: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
    
    public boolean asignarEspacioBodega(String guia, int idUsuario, String pasillo, String fila, String espacio) {
        String sql = "{CALL pa_insertPaquete_Bodega(?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setInt(2, idUsuario);
            star.setString(3, pasillo);
            star.setString(4, fila);
            star.setString(5, espacio);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al asignar espacio: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public int registrarUsuario(String nombre, String correo, String passwordHash,
                                String rol, String licencia, String sangre, String telefono) {
        String sql = "{CALL pa_insertUsuario(?, ?, ?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, nombre);
            star.setString(2, correo);
            star.setString(3, passwordHash);
            star.setString(4, rol);

            if (licencia == null) star.setNull(5, java.sql.Types.VARCHAR); else star.setString(5, licencia);
            if (sangre == null)   star.setNull(6, java.sql.Types.VARCHAR); else star.setString(6, sangre);
            if (telefono == null) star.setNull(7, java.sql.Types.VARCHAR); else star.setString(7, telefono);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ID_Usuario");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al registrar usuario: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return -1;
    }
 
    public boolean guardarListaPrecios(String nombreZona, double pesoBase, double precioBase,
                                       double excesoPeso, double costoManejo) {
        String sql = "{CALL pa_guardar_lista_precios(?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, nombreZona);
            star.setDouble(2, pesoBase);
            star.setDouble(3, precioBase);
            star.setDouble(4, excesoPeso);
            star.setDouble(5, costoManejo);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al guardar la zona de precios: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public boolean registrarVehiculo(String placa, String modelo, String seguro, double capacidad) {
        String sql = "{CALL pa_guardar_vehiculo(?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, placa);
            star.setString(2, modelo);
            star.setString(3, seguro);
            star.setDouble(4, capacidad);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "Ya existe un vehículo registrado con las placas: " + placa, "Placas duplicadas", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Error al registrar vehículo: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
            }
            return false;
        }
    }
    
    public boolean crearRuta(String folio, String placa, String licencia, int idPrecio, double limiteCarga) {
        String sql = "{CALL pa_crear_ruta_estatica(?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, folio);
            star.setString(2, placa);
            star.setString(3, licencia);
            star.setInt(4, idPrecio);
            star.setDouble(5, limiteCarga);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(null, "Ya existe una ruta registrada con el folio: " + folio, "Folio duplicado", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Aviso de Ruta", JOptionPane.WARNING_MESSAGE);
            }
            return false;
        }
    }
}