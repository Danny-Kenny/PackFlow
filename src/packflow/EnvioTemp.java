/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author Danny
 */
public class EnvioTemp {
    // Bandera para saber si hay un envío a medias
    public static boolean enProceso = false;

    // Datos del Remitente
    public static String nomRem;
    public static String dirRem;
    public static String cpRem;
    public static String telfRem;
    public static String correoRem;
    public static boolean requiereFactura;
    public static String rfcRem;

    // Datos del Destinatario
    public static String nomDes;
    public static String dirDes;
    public static String cpDes;
    public static String telfDes;
    public static String correoDes;

    // Limpia todas las variables al cancelar o al terminar el envío
    public static void limpiar() {
        enProceso = false;
        nomRem = null;
        dirRem = null;
        cpRem = null;
        telfRem = null;
        correoRem = null;
        requiereFactura = false;
        rfcRem = null;
        nomDes = null;
        dirDes = null;
        cpDes = null;
        telfDes = null;
        correoDes = null;
    }
}
