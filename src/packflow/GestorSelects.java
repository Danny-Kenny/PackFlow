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
import javax.swing.table.DefaultTableModel;
import org.mindrot.jbcrypt.BCrypt;

public class GestorSelects {
    PackFlow BD = new PackFlow();
    Connection cone = BD.getConnection();
    
    private DefaultTableModel crearModeloNoEditable (String[] columnas){
        return new DefaultTableModel(null, columnas){
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };
    }
    
    public boolean iniciarLogin(String mail, String password){
        String sql = "{CALL pa_autenticador(?)}";
        try {
            CallableStatement star = cone.prepareCall(sql);
            star.setString(1, mail);
            ResultSet rs = star.executeQuery();
            
            if (rs.next()){
                int id = rs.getInt("ID_Usuario");
                String nombre = rs.getString("Nombre_Us");
                String passBD = rs.getString("Password_Us");
                String estado = rs.getString("Estado_Us");
                String rol = rs.getString("Nombre_Rol");
                
                if (!estado.equalsIgnoreCase("Activo")){
                    JOptionPane.showMessageDialog(null, "Tu cuenta está desactivada.", "Acceso denegado", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                
                if (BCrypt.checkpw(password, passBD)){
                    Sesion.iniciarSesion(id, nombre, rol);
                    return true;
                } else {
                    JOptionPane.showMessageDialog(null, "Contraseña incorrecta", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
            } else {
                JOptionPane.showMessageDialog(null, "No tenemos tu cuenta vinculada", "Acceso Denegado", JOptionPane.WARNING_MESSAGE);
                return false;
            }  
        } catch (SQLException e){
            JOptionPane.showMessageDialog(null, "Error al iniciar sesión: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (IllegalArgumentException e){
            JOptionPane.showMessageDialog(null, "La contraseña guardada en la BD no tiene formato BCrypt.",
                    "Error de formato", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }  
}
