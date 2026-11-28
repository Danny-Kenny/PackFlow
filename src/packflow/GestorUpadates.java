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
    
}
