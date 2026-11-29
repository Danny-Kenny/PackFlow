/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author lenovo
 */
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class GestorDelete {
    PackFlow BD = new PackFlow();
    Connection cone = BD.getConnection();
    
    public boolean eliminarListaPrecios(int idPrecio) {
        String sql = "{CALL pa_eliminar_lista_precios(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setInt(1, idPrecio);
            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Problema de Relación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean eliminarVehiculo(String placa) {
        String sql = "{CALL pa_eliminar_vehiculo(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, placa);

            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Problema de Relación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
    
    public boolean eliminarRuta(String folio) {
        String sql = "{CALL pa_eliminar_ruta(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, folio);
            star.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Problema de Relación", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
