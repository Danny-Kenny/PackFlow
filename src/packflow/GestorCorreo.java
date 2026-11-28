/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author lenovo
 */
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class GestorCorreo {
    private static final String EMAIL = "segurogomms@gmail.com";
    private static final String PASSWORD = "mdzeqiwqwgaqzktk";
    
    private static void enviarHtml(String correoDestino, String asunto, String html) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(EMAIL, PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL, "PackFlow Paquetería"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(correoDestino));
            message.setSubject(asunto);
            message.setContent(html, "text/html; charset=UTF-8");
            Transport.send(message);
            System.out.println("Correo enviado correctamente a: " + correoDestino);
        } catch (Exception e) {
            System.err.println("No se pudo enviar el correo: " + e.getMessage());
        }
    }

    // ==================== 1. CORREO DE RECIBO (CON PIN) ====================
    public static void enviarRecibo(
            String correoDestino, String guia, String pin,
            String nomRem, String nomDes, String dirDes, String cpDes,
            String rfc, String tipoPaq, String prioridad, String manejo,
            double valZona, double exceso, double costoManejo, double total) {

        String bloqueRfc = (rfc != null && !rfc.isEmpty())
                ? "<tr><td style=\"padding:6px 0;color:#607D8B;\">RFC Facturación:</td>"
                + "<td style=\"padding:6px 0;text-align:right;font-weight:700;color:#263238;\">" + rfc + "</td></tr>"
                : "";

        String plantilla = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;700&display=swap');
                        body { margin: 0; padding: 0; background-color: #E5E7EB; font-family: 'Poppins', Arial, sans-serif; }
                        .contenedor-principal { max-width: 500px; margin: 32px auto; background-color: #FFFFFF; border-radius: 16px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.08); }
                        .encabezado { background: linear-gradient(135deg, #4DB6AC 0%, #263238 100%); padding: 30px 24px; text-align: center; }
                        .logo-texto { font-size: 28px; font-weight: 700; color: #FFFFFF; letter-spacing: 1px; margin: 0; }
                        .logo-eslogan { font-size: 13px; color: #F6F3EA; margin: 4px 0 0 0; }
                        .cuerpo { padding: 28px 24px; }
                        .saludo { font-size: 16px; font-weight: 700; color: #263238; margin: 0 0 8px 0; }
                        .mensaje { font-size: 14px; color: #4B5563; line-height: 1.6; margin: 0 0 22px 0; }
                        .contenedor-codigo { background-color: #F6F3EA; border: 2px dashed #4DB6AC; border-radius: 12px; padding: 20px; text-align: center; margin-bottom: 22px; }
                        .etiqueta-codigo { font-size: 11px; font-weight: 700; color: #607D8B; text-transform: uppercase; letter-spacing: 2px; margin: 0 0 6px 0; }
                        .guia { font-size: 26px; font-weight: 700; color: #263238; letter-spacing: 2px; margin: 0 0 14px 0; }
                        .codigo { font-size: 32px; font-weight: 700; color: #C9A227; letter-spacing: 8px; margin: 0; }
                        .tabla-detalle { width: 100%; border-collapse: collapse; font-size: 13px; margin-bottom: 20px; }
                        .advertencia { background-color: #FEF3C7; border-left: 4px solid #C9A227; border-radius: 0 8px 8px 0; padding: 12px 16px; margin-bottom: 20px; }
                        .advertencia-texto { font-size: 13px; color: #78350F; margin: 0; line-height: 1.5; }
                        .divisor { border: none; border-top: 1px solid #E5E7EB; margin: 18px 0; }
                        .pie { background-color: #F6F3EA; padding: 18px 24px; text-align: center; border-top: 1px solid #E5E7EB; }
                        .pie-texto { font-size: 12px; color: #607D8B; margin: 0; line-height: 1.5; }
                        .pie-marca { font-size: 14px; font-weight: 700; color: #263238; margin: 6px 0 0 0; }
                    </style>
                </head>
                <body>
                    <div class="contenedor-principal">
                        <div class="encabezado">
                            <h1 class="logo-texto">PackFlow</h1>
                            <p class="logo-eslogan">Recibo de Envío</p>
                        </div>
                        <div class="cuerpo">
                            <p class="saludo">Hola, {{NOM_REM}}</p>
                            <p class="mensaje">
                                Tu envío ha sido registrado exitosamente en <strong>PackFlow</strong>.
                                Conserva tu número de guía para rastrearlo y comparte el PIN únicamente
                                con la persona autorizada para recibir el paquete.
                            </p>
                            <div class="contenedor-codigo">
                                <p class="etiqueta-codigo">Número de Guía</p>
                                <p class="guia">{{GUIA}}</p>
                                <p class="etiqueta-codigo">PIN de Entrega</p>
                                <p class="codigo">{{PIN}}</p>
                            </div>
                            <table class="tabla-detalle">
                                {{BLOQUE_RFC}}
                                <tr>
                                    <td style="padding:6px 0;color:#607D8B;">Destinatario:</td>
                                    <td style="padding:6px 0;text-align:right;font-weight:700;color:#263238;">{{NOM_DES}}</td>
                                </tr>
                                <tr>
                                    <td style="padding:6px 0;color:#607D8B;">Destino:</td>
                                    <td style="padding:6px 0;text-align:right;color:#263238;">{{DIR_DES}} (C.P. {{CP_DES}})</td>
                                </tr>
                                <tr>
                                    <td style="padding:6px 0;color:#607D8B;">Servicio:</td>
                                    <td style="padding:6px 0;text-align:right;color:#263238;">{{TIPO_PAQ}} | {{PRIORIDAD}} | {{MANEJO}}</td>
                                </tr>
                            </table>
                            <hr class="divisor">
                            <table class="tabla-detalle">
                                <tr>
                                    <td style="padding:4px 0;color:#607D8B;">Tarifa Zona + Prioridad:</td>
                                    <td style="padding:4px 0;text-align:right;color:#263238;">$ {{VAL_ZONA}} MXN</td>
                                </tr>
                                <tr>
                                    <td style="padding:4px 0;color:#607D8B;">Exceso de Peso:</td>
                                    <td style="padding:4px 0;text-align:right;color:#263238;">$ {{EXCESO}} MXN</td>
                                </tr>
                                <tr>
                                    <td style="padding:4px 0;color:#607D8B;">Manejo Especial:</td>
                                    <td style="padding:4px 0;text-align:right;color:#263238;">$ {{COSTO_MANEJO}} MXN</td>
                                </tr>
                                <tr>
                                    <td style="padding:10px 0 0 0;font-size:16px;font-weight:700;color:#263238;">TOTAL PAGADO:</td>
                                    <td style="padding:10px 0 0 0;text-align:right;font-size:18px;font-weight:700;color:#C9A227;">$ {{TOTAL}} MXN</td>
                                </tr>
                            </table>
                            <div class="advertencia">
                                <p class="advertencia-texto">
                                    <strong>Importante:</strong> El repartidor solicitará el <strong>PIN de Entrega</strong>
                                    al momento de entregar el paquete. No lo compartas con terceros.
                                </p>
                            </div>
                        </div>
                        <div class="pie">
                            <p class="pie-texto">
                                Este es un comprobante automático generado por PackFlow.<br>
                                Por favor, no respondas a este correo.
                            </p>
                            <p class="pie-marca">Equipo PackFlow</p>
                        </div>
                    </div>
                </body>
                </html>
                """;

        String html = plantilla
                .replace("{{NOM_REM}}", nomRem)
                .replace("{{GUIA}}", guia)
                .replace("{{PIN}}", pin)
                .replace("{{BLOQUE_RFC}}", bloqueRfc)
                .replace("{{NOM_DES}}", nomDes)
                .replace("{{DIR_DES}}", dirDes)
                .replace("{{CP_DES}}", cpDes)
                .replace("{{TIPO_PAQ}}", tipoPaq)
                .replace("{{PRIORIDAD}}", prioridad)
                .replace("{{MANEJO}}", manejo)
                .replace("{{VAL_ZONA}}", String.format("%.2f", valZona))
                .replace("{{EXCESO}}", String.format("%.2f", exceso))
                .replace("{{COSTO_MANEJO}}", String.format("%.2f", costoManejo))
                .replace("{{TOTAL}}", String.format("%.2f", total));

        enviarHtml(correoDestino, "PackFlow - Recibo de Envío | Guía " + guia, html);
    }

    // ==================== 2. CORREO DE FACTURA CFDI 4.0 (SIN PIN) ====================
    public static void enviarFacturaCFDI(
            String correoDestino, String uuid, String guia,
            String nomRem, String rfcRem, String cpRem,
            String tipoPaq, String prioridad, String manejo, double total) {

        double subtotal = Math.round((total / 1.16) * 100.0) / 100.0;
        double iva = Math.round((total - subtotal) * 100.0) / 100.0;
        String fechaEmision = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        String selloSimulado = "PF" + uuid.replace("-", "") + "Q9X8M2L7K4P1Z6R3V5N0B8C2D4F6H8J0==";

        String plantilla = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { margin: 0; padding: 0; background-color: #E5E7EB; font-family: Arial, Helvetica, sans-serif; }
                        .factura { max-width: 620px; margin: 28px auto; background-color: #FFFFFF; border-radius: 10px; overflow: hidden; border: 1px solid #CBD5E1; }
                        .header { background-color: #263238; color: #FFFFFF; padding: 22px 26px; }
                        .titulo { font-size: 20px; font-weight: 700; margin: 0; letter-spacing: 0.5px; }
                        .subtitulo { font-size: 12px; color: #4DB6AC; margin: 4px 0 0 0; text-transform: uppercase; letter-spacing: 1px; }
                        .contenido { padding: 22px 26px; color: #1F2937; font-size: 12px; }
                        .caja-fiscal { background-color: #F6F3EA; border: 1px solid #D1D5DB; border-radius: 6px; padding: 12px 14px; margin-bottom: 18px; }
                        .sec-titulo { font-size: 11px; font-weight: 700; color: #263238; text-transform: uppercase; border-bottom: 2px solid #4DB6AC; padding-bottom: 4px; margin: 16px 0 8px 0; }
                        table { width: 100%; border-collapse: collapse; }
                        .tbl-conceptos th { background-color: #263238; color: #FFFFFF; font-size: 11px; padding: 8px 6px; text-align: left; }
                        .tbl-conceptos td { border-bottom: 1px solid #E5E7EB; padding: 8px 6px; font-size: 12px; }
                        .sello { background-color: #F8FAFC; border: 1px solid #E2E8F0; border-radius: 6px; padding: 10px; font-family: monospace; font-size: 10px; color: #475569; word-break: break-all; margin-top: 16px; }
                        .pie { background-color: #F6F3EA; padding: 14px 26px; text-align: center; font-size: 11px; color: #607D8B; border-top: 1px solid #E5E7EB; }
                    </style>
                </head>
                <body>
                    <div class="factura">
                        <div class="header">
                            <table style="width:100%;">
                                <tr>
                                    <td>
                                        <p class="titulo">PACKFLOW LOGÍSTICA Y PAQUETERÍA S.A. DE C.V.</p>
                                        <p class="subtitulo">Comprobante Fiscal Digital por Internet (CFDI 4.0)</p>
                                    </td>
                                    <td style="text-align:right;color:#F6F3EA;font-size:12px;">
                                        <strong>Tipo:</strong> I - Ingreso<br>
                                        <strong>Folio:</strong> {{GUIA}}
                                    </td>
                                </tr>
                            </table>
                        </div>

                        <div class="contenido">
                            <div class="caja-fiscal">
                                <table>
                                    <tr>
                                        <td style="padding:3px 0;"><strong>Folio Fiscal (UUID):</strong> {{UUID}}</td>
                                    </tr>
                                    <tr>
                                        <td style="padding:3px 0;"><strong>Fecha y Hora de Certificación:</strong> {{FECHA}}</td>
                                    </tr>
                                    <tr>
                                        <td style="padding:3px 0;"><strong>Lugar de Expedición:</strong> C.P. 03720 (CDMX, México) &nbsp;|&nbsp; <strong>No. Certificado SAT:</strong> 00001000000504465028</td>
                                    </tr>
                                </table>
                            </div>

                            <table>
                                <tr>
                                    <td style="width:50%;vertical-align:top;padding-right:10px;">
                                        <div class="sec-titulo">Datos del Emisor</div>
                                        <strong>Razón Social:</strong> PackFlow Logística y Paquetería S.A. de C.V.<br>
                                        <strong>RFC:</strong> PFL260101ABC<br>
                                        <strong>Régimen Fiscal:</strong> 601 - General de Ley Personas Morales
                                    </td>
                                    <td style="width:50%;vertical-align:top;padding-left:10px;">
                                        <div class="sec-titulo">Datos del Receptor</div>
                                        <strong>Nombre / Razón Social:</strong> {{NOM_REM}}<br>
                                        <strong>RFC:</strong> {{RFC_REM}}<br>
                                        <strong>Domicilio Fiscal (C.P.):</strong> {{CP_REM}}<br>
                                        <strong>Uso CFDI:</strong> G03 - Gastos en general
                                    </td>
                                </tr>
                            </table>

                            <div class="sec-titulo">Conceptos</div>
                            <table class="tbl-conceptos">
                                <tr>
                                    <th>ClaveProdServ</th>
                                    <th>Cant.</th>
                                    <th>Unidad</th>
                                    <th>Descripción</th>
                                    <th style="text-align:right;">Valor Unit.</th>
                                    <th style="text-align:right;">Importe</th>
                                </tr>
                                <tr>
                                    <td>78102200</td>
                                    <td>1</td>
                                    <td>E48 - Servicio</td>
                                    <td>Servicio de paquetería y mensajería ({{TIPO_PAQ}} / {{PRIORIDAD}} / {{MANEJO}}) - Guía {{GUIA}}</td>
                                    <td style="text-align:right;">$ {{SUBTOTAL}}</td>
                                    <td style="text-align:right;">$ {{SUBTOTAL}}</td>
                                </tr>
                            </table>

                            <table style="margin-top:14px;">
                                <tr>
                                    <td style="width:55%;vertical-align:top;font-size:11px;color:#4B5563;">
                                        <strong>Moneda:</strong> MXN - Peso Mexicano<br>
                                        <strong>Método de Pago:</strong> PUE - Pago en una sola exhibición<br>
                                        <strong>Forma de Pago:</strong> 01 - Efectivo / Mostrador<br>
                                        <strong>Objeto de Impuesto:</strong> 02 - Sí objeto de impuesto
                                    </td>
                                    <td style="width:45%;vertical-align:top;">
                                        <table>
                                            <tr>
                                                <td style="padding:4px 0;color:#607D8B;">Subtotal:</td>
                                                <td style="padding:4px 0;text-align:right;">$ {{SUBTOTAL}} MXN</td>
                                            </tr>
                                            <tr>
                                                <td style="padding:4px 0;color:#607D8B;">IVA Trasladado (16%):</td>
                                                <td style="padding:4px 0;text-align:right;">$ {{IVA}} MXN</td>
                                            </tr>
                                            <tr style="border-top:2px solid #263238;">
                                                <td style="padding:8px 0 0 0;font-size:14px;font-weight:700;color:#263238;">TOTAL:</td>
                                                <td style="padding:8px 0 0 0;text-align:right;font-size:15px;font-weight:700;color:#C9A227;">$ {{TOTAL}} MXN</td>
                                            </tr>
                                        </table>
                                    </td>
                                </tr>
                            </table>

                            <div class="sello">
                                <strong>Sello Digital del CFDI:</strong><br>
                                {{SELLO}}<br><br>
                                <strong>Cadena Original del Complemento de Certificación Digital del SAT:</strong><br>
                                ||1.1|{{UUID}}|{{FECHA}}|PFL260101ABC|{{SELLO}}|00001000000504465028||
                            </div>
                        </div>

                        <div class="pie">
                            Este documento es una representación impresa de un CFDI (versión 4.0 — Simulación académica PackFlow).<br>
                            Verifique sus comprobantes en el portal oficial del SAT.
                        </div>
                    </div>
                </body>
                </html>
                """;

        String html = plantilla
                .replace("{{GUIA}}", guia)
                .replace("{{UUID}}", uuid)
                .replace("{{FECHA}}", fechaEmision)
                .replace("{{NOM_REM}}", nomRem)
                .replace("{{RFC_REM}}", rfcRem)
                .replace("{{CP_REM}}", cpRem)
                .replace("{{TIPO_PAQ}}", tipoPaq)
                .replace("{{PRIORIDAD}}", prioridad)
                .replace("{{MANEJO}}", manejo)
                .replace("{{SUBTOTAL}}", String.format("%.2f", subtotal))
                .replace("{{IVA}}", String.format("%.2f", iva))
                .replace("{{TOTAL}}", String.format("%.2f", total))
                .replace("{{SELLO}}", selloSimulado);

        enviarHtml(correoDestino, "PackFlow - Factura CFDI 4.0 | Guía " + guia, html);
    }
    
    public static void enviarCredenciales(
            String correoDestino, String nombre, String rol,
            int idEmpleado, String passwordPlana) {

        String plantilla = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        @import url('https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;700&display=swap');
                        body { margin: 0; padding: 0; background-color: #E5E7EB; font-family: 'Poppins', Arial, sans-serif; }
                        .contenedor-principal { max-width: 500px; margin: 32px auto; background-color: #FFFFFF; border-radius: 16px; overflow: hidden; box-shadow: 0 4px 24px rgba(0,0,0,0.08); }
                        .encabezado { background: linear-gradient(135deg, #4DB6AC 0%, #263238 100%); padding: 30px 24px; text-align: center; }
                        .logo-texto { font-size: 28px; font-weight: 700; color: #FFFFFF; letter-spacing: 1px; margin: 0; }
                        .logo-eslogan { font-size: 13px; color: #F6F3EA; margin: 4px 0 0 0; }
                        .cuerpo { padding: 28px 24px; }
                        .saludo { font-size: 16px; font-weight: 700; color: #263238; margin: 0 0 8px 0; }
                        .mensaje { font-size: 14px; color: #4B5563; line-height: 1.6; margin: 0 0 22px 0; }
                        .contenedor-codigo { background-color: #F6F3EA; border: 2px dashed #4DB6AC; border-radius: 12px; padding: 20px; text-align: center; margin-bottom: 22px; }
                        .etiqueta-codigo { font-size: 11px; font-weight: 700; color: #607D8B; text-transform: uppercase; letter-spacing: 2px; margin: 0 0 4px 0; }
                        .id-emp { font-size: 26px; font-weight: 700; color: #263238; letter-spacing: 2px; margin: 0 0 14px 0; }
                        .password { font-size: 24px; font-weight: 700; color: #C9A227; letter-spacing: 3px; margin: 0; }
                        .tabla-detalle { width: 100%; border-collapse: collapse; font-size: 13px; margin-bottom: 20px; }
                        .advertencia { background-color: #FEF3C7; border-left: 4px solid #C9A227; border-radius: 0 8px 8px 0; padding: 12px 16px; margin-bottom: 20px; }
                        .advertencia-texto { font-size: 13px; color: #78350F; margin: 0; line-height: 1.5; }
                        .pie { background-color: #F6F3EA; padding: 18px 24px; text-align: center; border-top: 1px solid #E5E7EB; }
                        .pie-texto { font-size: 12px; color: #607D8B; margin: 0; line-height: 1.5; }
                        .pie-marca { font-size: 14px; font-weight: 700; color: #263238; margin: 6px 0 0 0; }
                    </style>
                </head>
                <body>
                    <div class="contenedor-principal">
                        <div class="encabezado">
                            <h1 class="logo-texto">PackFlow</h1>
                            <p class="logo-eslogan">Bienvenida y Credenciales de Acceso</p>
                        </div>
                        <div class="cuerpo">
                            <p class="saludo">¡Bienvenido(a), {{NOMBRE}}!</p>
                            <p class="mensaje">
                                Tu cuenta de empleado ha sido dada de alta en <strong>PackFlow</strong>.
                                A continuación te compartimos tus datos para ingresar al sistema:
                            </p>
                            <div class="contenedor-codigo">
                                <p class="etiqueta-codigo">ID de Empleado</p>
                                <p class="id-emp">#{{ID_EMPLEADO}}</p>
                                <p class="etiqueta-codigo">Contraseña de Acceso</p>
                                <p class="password">{{PASSWORD}}</p>
                            </div>
                            <table class="tabla-detalle">
                                <tr>
                                    <td style="padding:6px 0;color:#607D8B;">Usuario (Correo):</td>
                                    <td style="padding:6px 0;text-align:right;font-weight:700;color:#263238;">{{CORREO}}</td>
                                </tr>
                                <tr>
                                    <td style="padding:6px 0;color:#607D8B;">Rol Asignado:</td>
                                    <td style="padding:6px 0;text-align:right;font-weight:700;color:#4DB6AC;">{{ROL}}</td>
                                </tr>
                            </table>
                            <div class="advertencia">
                                <p class="advertencia-texto">
                                    <strong>Importante:</strong> Tus credenciales son personales e intransferibles.
                                    No las compartas con terceros; si tienes problemas para acceder, comunícate con Administración.
                                </p>
                            </div>
                        </div>
                        <div class="pie">
                            <p class="pie-texto">
                                Este es un correo automático generado por PackFlow.<br>
                                Por favor, no respondas a este mensaje.
                            </p>
                            <p class="pie-marca">Equipo PackFlow</p>
                        </div>
                    </div>
                </body>
                </html>
                """;

        String html = plantilla
                .replace("{{NOMBRE}}", nombre)
                .replace("{{ID_EMPLEADO}}", String.valueOf(idEmpleado))
                .replace("{{PASSWORD}}", passwordPlana)
                .replace("{{CORREO}}", correoDestino)
                .replace("{{ROL}}", rol);

        enviarHtml(correoDestino, "Envío de credenciales PackFlow", html);
    }
}
