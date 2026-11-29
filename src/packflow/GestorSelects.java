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
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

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
    
    public DefaultTableModel listarEnviosActivos() {
        String[] columnas = {
            "No. Guía", "Remitente", "Teléfono", "Fecha Envío",
            "Estado", "Fecha Entrega", "Repartidor", "Pines Disp."
        };
        DefaultTableModel modelo = crearModeloNoEditable(columnas);
        String sql = "{CALL pa_listar_envios_activos()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {

            while (rs.next()) {
                String fechaEntrega = rs.getString("Fecha_Entrega_Env");
                Object[] fila = {
                    rs.getString("Guia_Env"),
                    rs.getString("Nombre_Rem"),
                    rs.getString("Telf_Rem"),
                    rs.getString("Fecha_Env"),
                    rs.getString("Estado_Env"),
                    (fechaEntrega != null) ? fechaEntrega : "Pendiente",
                    rs.getString("Repartidor"),
                    rs.getInt("Pines_Disponibles")
                };
                modelo.addRow(fila);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar envíos activos: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }

        return modelo;
    }
    
    public Map<String, String> buscarEnvioPorGuia(String guia) {
        String sql = "{CALL pa_buscar_envio_guia(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    Map<String, String> datos = new HashMap<>();

                    datos.put("fechaEnvio", rs.getString("Fecha_Env"));
                    datos.put("tiempoEnvio", rs.getString("Prioridad_Env")
                            + " (" + rs.getInt("Dias_Transcurridos") + " días)");
                    datos.put("estado", rs.getString("Estado_Env"));

                    String detalle = "=== TICKETS REPORTADOS ===\n"
                            + rs.getString("Tickets_Reportados") + "\n\n"
                            + "=== DETALLE DEL ENVÍO ===\n"
                            + "Paquete: " + rs.getString("TipoPaq_Env")
                            + " | Trato: " + rs.getString("Trato_Env") + "\n"
                            + "Total: $" + String.format("%.2f", rs.getDouble("Total_Cot")) + " MXN\n"
                            + "Pines disponibles: " + rs.getInt("Pines_Disponibles") + "\n\n"
                            + "=== LOGÍSTICA Y CONTACTO ===\n"
                            + "Remitente: " + rs.getString("Nombre_Rem") + " (" + rs.getString("Telf_Rem") + ")\n"
                            + "Destinatario: " + rs.getString("Nombre_Des") + " (" + rs.getString("Telf_Des") + ")\n"
                            + "Destino: " + rs.getString("Dirrecion_Des") + ", C.P. " + rs.getString("CP_Des") + "\n"
                            + "Ruta: " + rs.getString("Folio_Rut") + " | Vehículo: " + rs.getString("Placa_Veh") + "\n"
                            + "Repartidor: " + rs.getString("Repartidor") + "\n"
                            + "Bodega: " + rs.getString("Ubicacion_Bodega");

                    datos.put("detalle", detalle);
                    return datos;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar la guía: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }

        return null;
    }
    
    public Map<String, String> obtenerTarifaPorCP(String cp) {
        String sql = "{CALL pa_obtener_tarifa_cp(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, cp);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    Map<String, String> tarifa = new HashMap<>();
                    tarifa.put("idPrecio", rs.getString("ID_Precio"));
                    tarifa.put("zona", rs.getString("NombreZona_Pre"));
                    tarifa.put("pesoBase", rs.getString("PesoBase_Pre"));
                    tarifa.put("precioBase", rs.getString("PrecioBase_Pre"));
                    tarifa.put("excesoPeso", rs.getString("ExcesoPeso_Pre"));
                    tarifa.put("costoManejo", rs.getString("CostoManejo_Pre"));
                    return tarifa;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al consultar tarifa: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
    
    public DefaultTableModel buscarAlmacen(String guia, String estado) {
        String[] columnas = {"Guía", "Pasillo", "Fila", "Espacio", "Fecha Ingreso", "Fecha Salida"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);

        String sql = "{CALL pa_buscar_almacen(?, ?)}";
        
        try (CallableStatement star = cone.prepareCall(sql)) {
            if (guia == null || guia.trim().isEmpty()) {
                star.setNull(1, java.sql.Types.VARCHAR);
            } else {
                star.setString(1, guia.trim());
            }

            if (estado == null || estado.trim().isEmpty() || estado.equals("Todos")) {
                star.setNull(2, java.sql.Types.VARCHAR);
            } else {
                star.setString(2, estado.trim());
            }

            try (ResultSet rs = star.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("Guia_Env"),
                        rs.getString("Pasillo_Alm"),
                        rs.getString("Fila_Alm"),
                        rs.getString("Espacio_Alm"),
                        rs.getString("FechaIn_Alm"),
                        rs.getString("FechaOut_Alm")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al consultar almacén: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
    
    public DefaultTableModel buscarEntregasRepartidor(int idUsuario, String guia) {
        String[] columnas = {"Guía", "C.P.", "Dirección"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);

        String sql = "{CALL pa_buscar_entregas_repartidor(?, ?)}";
        boolean esBusqueda = (guia != null && !guia.trim().isEmpty());
        int total = 0;

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setInt(1, idUsuario);
            if (!esBusqueda) {
                star.setNull(2, java.sql.Types.VARCHAR);
            } else {
                star.setString(2, guia.trim());
            }

            try (ResultSet rs = star.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("Guia_Env"),
                        rs.getString("CP_Des"),
                        rs.getString("Dirrecion_Des")
                    });
                    total++;
                }
            }

            if (esBusqueda && total == 0) {
                return null;
            }

            String etiqueta = esBusqueda ? "COINCIDENCIAS" : "TOTAL PENDIENTES";
            modelo.insertRow(0, new Object[]{etiqueta, total + " paq.", "---"});

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al consultar entregas: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
    
    public java.util.Map<String, String> obtenerDetalleEntrega(String guia) {
        String sql = "{CALL pa_detalle_entrega_repartidor(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, guia);

            try (ResultSet rs = star.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, String> datos = new java.util.HashMap<>();
                    datos.put("Guia_Env",           rs.getString("Guia_Env"));
                    datos.put("Trato_Env",          rs.getString("Trato_Env"));
                    datos.put("TipoPaq_Env",        rs.getString("TipoPaq_Env"));
                    datos.put("Prioridad_Env",      rs.getString("Prioridad_Env"));
                    datos.put("Estado_Env",         rs.getString("Estado_Env"));
                    datos.put("ValRep_Env",         rs.getString("ValRep_Env"));
                    datos.put("Intentos_Restantes", String.valueOf(rs.getInt("Intentos_Restantes")));
                    datos.put("Nombre_Des",         rs.getString("Nombre_Des"));
                    datos.put("Telf_Des",           rs.getString("Telf_Des"));
                    datos.put("Direccion_Completa", rs.getString("Direccion_Completa"));
                    datos.put("Pin_Env", rs.getString("Pin_Env"));
                    return datos;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al obtener detalle del envío: " + e.getMessage(),
                    "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }
    
    public DefaultTableModel listarListaPrecios() {
        String[] columnas = {"ID", "Zona", "Peso Base", "Precio Base", "Exceso Peso", "Costo Manejo", "Estado"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);
        String sql = "{CALL pa_listar_lista_precios()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("ID"),
                    rs.getString("Zona"),
                    String.format("%.2f", rs.getDouble("Peso Base")),
                    String.format("%.2f", rs.getDouble("Precio Base")),
                    String.format("%.2f", rs.getDouble("Exceso Peso")),
                    String.format("%.2f", rs.getDouble("Costo Manejo")),
                    rs.getString("Estado")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar la lista de precios: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
    
    public DefaultTableModel listarIncidenciasGestion() {
        String[] columnas = {"ID", "Guía", "Tipo", "Estado", "Días", "Fecha", "Descripción"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);
        String sql = "{CALL pa_listar_incidencias_gestion()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("ID_Inciden"),
                    rs.getString("Guia_Env"),
                    rs.getString("Tipo_Inc"),
                    rs.getString("Estado_Inc"),
                    rs.getInt("Dias_Transcurridos"),
                    rs.getString("Fecha_Inc"),
                    rs.getString("Desc_Inc")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar incidencias: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
    
    public DefaultTableModel listarVehiculos() {
        String[] columnas = {"Placas", "Modelo", "Póliza Seguro", "Capacidad (kg)", "Estado"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);
        String sql = "{CALL pa_listar_vehiculos()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getString("Placas"),
                    rs.getString("Modelo"),
                    rs.getString("Póliza Seguro"),
                    String.format("%.2f", rs.getDouble("Capacidad (kg)")),
                    rs.getString("Estado")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar la flotilla: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }
    
    public List<Object[]> obtenerRutasPorEstado(boolean soloActivas) {
        List<Object[]> lista = new ArrayList<>();
        String sql = soloActivas ? "{CALL pa_listar_rutas_activas()}" : "{CALL pa_listar_rutas_deshabilitadas()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("Folio_Rut"),
                    rs.getString("Placa_Veh"),
                    rs.getString("Licencia_Rep"),
                    String.format("%.2f / %.2f", rs.getDouble("CargaAct_Rut"), rs.getDouble("LimiteCarg_Rut")),
                    rs.getInt("ID_Precio") + " - " + rs.getString("NombreZona_Pre"),
                    rs.getDouble("LimiteCarg_Rut"), // índice 5 (dato interno)
                    rs.getString("Estado_Rut")      // índice 6 (dato interno)
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar rutas: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public List<String> obtenerDisponiblesRuta(String tipo) {
        List<String> opciones = new ArrayList<>();
        String sql = "{CALL pa_obtener_disponibles_ruta(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, tipo);
            try (ResultSet rs = star.executeQuery()) {
                while (rs.next()) {
                    opciones.add(rs.getString("Opcion"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar opciones (" + tipo + "): " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return opciones;
    }
 
    public DefaultTableModel listarPaquetesAsignados(String guia) {
        String[] columnas = {"Guía", "Ruta", "Estado", "Zona"};
        DefaultTableModel modelo = crearModeloNoEditable(columnas);
        String sql = "{CALL pa_listar_paquetes_asignados(?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            if (guia == null || guia.trim().isEmpty()) {
                star.setNull(1, java.sql.Types.VARCHAR);
            } else {
                star.setString(1, guia.trim());
            }

            try (ResultSet rs = star.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("Guia_Env"),
                        rs.getString("Folio_Rut"),
                        rs.getString("Estado_Env"),
                        rs.getString("Zona")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar paquetes: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return modelo;
    }

    public List<Object[]> obtenerGuiasPendientesRuta() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "{CALL pa_listar_guias_pendientes_ruta()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("Guia_Env"),
                    rs.getString("Prioridad_Env"),
                    rs.getString("Zona"),
                    String.format("%.2f kg", rs.getDouble("Peso_Real"))
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar guías pendientes: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public List<String> obtenerRutasDisponiblesPaquete() {
        List<String> opciones = new ArrayList<>();
        String sql = "{CALL pa_listar_rutas_disponibles_paquete()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {
            while (rs.next()) {
                opciones.add(rs.getString("Opcion"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar rutas activas: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return opciones;
    }
    
    public List<Object[]> obtenerDatosDashboardRutas() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "{CALL pa_dashboard_rutas()}";

        try (CallableStatement star = cone.prepareCall(sql);
             ResultSet rs = star.executeQuery()) {
            while (rs.next()) {
                double carga  = rs.getDouble("CargaAct_Rut");
                double limite = rs.getDouble("LimiteCarg_Rut");
                int pct       = Math.min(rs.getInt("Ocupacion"), 100);

                lista.add(new Object[]{
                    rs.getString("Folio_Rut"),
                    rs.getString("Conductor"),
                    rs.getInt("Paquetes"),
                    String.format("%.1f / %.1f kg", carga, limite),
                    pct
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar el dashboard: " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }
    
    public List<Object[]> obtenerReporteAdmin(String tipo, java.sql.Date fechaIni, java.sql.Date fechaFin) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "{CALL pa_reporte_administrativo(?, ?, ?)}";

        try (CallableStatement star = cone.prepareCall(sql)) {
            star.setString(1, tipo);
            star.setDate(2, fechaIni);
            star.setDate(3, fechaFin);

            try (ResultSet rs = star.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                        rs.getString("Concepto"),
                        rs.getString("Detalle"),
                        rs.getInt("Cantidad"),
                        rs.getDouble("Valor")
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al generar reporte (" + tipo + "): " + e.getMessage(), "Error BD", JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }
}
