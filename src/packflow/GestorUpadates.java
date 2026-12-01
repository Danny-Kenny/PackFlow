/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 *
 * @author lenovo
 */
public class GestorUpadates {
    PackFlow BD = new PackFlow();
    Connection cone = BD.getConnection();
    
    public boolean actualizarEstadoBodega(String guia, String nuevoEstado) {
        String sql = "{CALL pa_update_estado_bodega(?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setString(2, nuevoEstado);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Almacén", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
 
    public boolean validarCargaRepartidor(String guia, String validacion, int idUsuario) {
        String sql = "{CALL pa_validar_carga_repartidor(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setString(2, validacion);
            star.setInt(3, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Validación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean procesarEntrega(String guia, boolean pinValido, int idUsuario) {
        String sql = "{CALL pa_procesar_entrega(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setBoolean(2, pinValido);
            star.setInt(3, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al procesar entrega: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    public boolean reagendarEntrega(String guia, int idUsuario) {
        String sql = "{CALL pa_reagendar_entrega(?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setInt(2, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean actualizarListaPrecios(int idPrecio, Double pesoBase, Double precioBase, Double excesoPeso, Double costoManejo, String estado) {
        String sql = "{CALL pa_actualizar_lista_precios(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setInt(1, idPrecio);

            if (pesoBase == null) {
                star.setNull(2, java.sql.Types.DECIMAL);
            } else {
                star.setDouble(2, pesoBase);
            }

            if (precioBase == null) {
                star.setNull(3, java.sql.Types.DECIMAL);
            } else {
                star.setDouble(3, precioBase);
            }

            if (excesoPeso == null) {
                star.setNull(4, java.sql.Types.DECIMAL);
            } else {
                star.setDouble(4, excesoPeso);
            }

            if (costoManejo == null) {
                star.setNull(5, java.sql.Types.DECIMAL);
            } else {
                star.setDouble(5, costoManejo);
            }

            if (estado == null || estado.trim().isEmpty()) {
                star.setNull(6, java.sql.Types.VARCHAR);
            } else {
                star.setString(6, estado);
            }

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Aviso de Actualización", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean actualizarIncidencia(int idInciden, String nuevoEstado, int idUsuario) {
        String sql = "{CALL pa_actualizar_incidencia(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setInt(1, idInciden);
            star.setString(2, nuevoEstado);
            star.setInt(3, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Incidencia", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean actualizarVehiculo(String placaActual, String placaNueva, String nuevoEstado) {
        String sql = "{CALL pa_actualizar_vehiculo(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, placaActual);

            if (placaNueva == null || placaNueva.trim().isEmpty()) {
                star.setNull(2, java.sql.Types.VARCHAR);
            } else {
                star.setString(2, placaNueva.trim().toUpperCase());
            }

            if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
                star.setNull(3, java.sql.Types.VARCHAR);
            } else {
                star.setString(3, nuevoEstado);
            }

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Aviso de Vehículo", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean actualizarRuta(String folio, String placaNueva, String licenciaNueva, Double limiteNuevo, Integer idPrecioNuevo, String estadoNuevo) {
        String sql = "{CALL pa_actualizar_ruta(?, ?, ?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, folio);

            if (placaNueva == null) star.setNull(2, java.sql.Types.VARCHAR);
            else star.setString(2, placaNueva);

            if (licenciaNueva == null) star.setNull(3, java.sql.Types.VARCHAR);
            else star.setString(3, licenciaNueva);

            if (limiteNuevo == null) star.setNull(4, java.sql.Types.DECIMAL);
            else star.setDouble(4, limiteNuevo);

            if (idPrecioNuevo == null) star.setNull(5, java.sql.Types.INTEGER);
            else star.setInt(5, idPrecioNuevo);

            if (estadoNuevo == null) star.setNull(6, java.sql.Types.VARCHAR);
            else star.setString(6, estadoNuevo);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Aviso de Ruta", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean asignarPaqueteRuta(String guia, String folioRuta, int idUsuario) {
        String sql = "{CALL pa_AsigPaquete_Ruta(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setString(2, folioRuta);
            star.setInt(3, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Asignación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    public boolean actualizarPaqueteRuta(String guia, String nuevaRuta, String nuevoEstado, int idUsuario) {
        String sql = "{CALL pa_actualizar_paquete_ruta(?, ?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);
            star.setString(2, nuevaRuta);
            star.setString(3, nuevoEstado);
            star.setInt(4, idUsuario);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Aviso de Actualización", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean reiniciarCargaRuta(String folioRuta) {
        String sql = "{CALL pa_reinicio_rutas_cargo(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            if (folioRuta == null || folioRuta.trim().isEmpty()) {
                star.setNull(1, java.sql.Types.VARCHAR); // Aplica a TODAS las rutas activas
            } else {
                star.setString(1, folioRuta.trim());     // Aplica solo a la ruta seleccionada
            }

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al realizar corte de carga: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
