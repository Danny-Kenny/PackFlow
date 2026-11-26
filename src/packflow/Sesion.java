/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author Danny
 */
public class Sesion {
    private static int Usuario;
    private static String NombreUsuario;
    private static String RolUsuario;
    
    public static void iniciarSesion (int ID, String nombre, String rol){
        Usuario = ID;
        NombreUsuario = nombre;
        RolUsuario = rol;
    }
    
    public static void cerrarSesion (){
        Usuario = 0;
        NombreUsuario = null;
        RolUsuario = null;
    }
    
    public static int getUsuario(){
        return Usuario;
    } 
    
    public static String getNombreUser(){
        return NombreUsuario;
    }
    
    public static String getRol(){
        return RolUsuario;
    }
}
