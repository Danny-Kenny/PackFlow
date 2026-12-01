/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author lenovo
 */
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import javax.swing.JOptionPane;

public class GestorPDF {
    private static final String CARPETA_ETIQUETAS =
            System.getProperty("user.home") + File.separator + "Documents" + File.separator + "PackFlow_Etiquetas";

    public static File generarEtiqueta(
            String guia, String nomDes, String dirDes, String cpDes,
            String telfDes, String tipoPaq, String prioridad, String manejo) {

        try {
            File directorio = new File(CARPETA_ETIQUETAS);
            if (!directorio.exists()) {
                directorio.mkdirs();
            }

            File archivoPDF = new File(directorio, guia + ".pdf");

            // Formato universal 4 x 6 pulgadas (10 x 15 cm) -> 288 x 432 pt
            Rectangle tamEtiqueta = new Rectangle(288, 432);
            Document doc = new Document(tamEtiqueta, 14, 14, 14, 14);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(archivoPDF));
            doc.open();

            Font fMarca   = new Font(Font.HELVETICA, 16, Font.BOLD, Color.WHITE);
            Font fBadge   = new Font(Font.HELVETICA, 9, Font.BOLD, Color.BLACK);
            Font fTitulo  = new Font(Font.HELVETICA, 8, Font.BOLD, Color.DARK_GRAY);
            Font fTexto   = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            Font fNegrita = new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK);
            Font fCP      = new Font(Font.HELVETICA, 22, Font.BOLD, Color.BLACK);

            // 1. Encabezado PackFlow + Prioridad / Tipo
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{58f, 42f});

            PdfPCell cMarca = new PdfPCell(new Phrase("PACKFLOW", fMarca));
            cMarca.setBackgroundColor(new Color(0, 105, 92));
            cMarca.setPadding(8);
            cMarca.setBorder(Rectangle.NO_BORDER);

            PdfPCell cPrio = new PdfPCell(new Phrase(prioridad.toUpperCase() + "\n" + tipoPaq, fBadge));
            cPrio.setHorizontalAlignment(Element.ALIGN_CENTER);
            cPrio.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cPrio.setBackgroundColor(new Color(240, 240, 240));
            cPrio.setPadding(6);

            header.addCell(cMarca);
            header.addCell(cPrio);
            doc.add(header);

            // 2. Aviso de manejo especial (solo Frágil / Peligroso)
            if (!manejo.equalsIgnoreCase("Normal")) {
                Paragraph pManejo = new Paragraph("MANEJO: " + manejo.toUpperCase(),
                        new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE));
                pManejo.setAlignment(Element.ALIGN_CENTER);

                PdfPTable tManejo = new PdfPTable(1);
                tManejo.setWidthPercentage(100);
                tManejo.setSpacingBefore(6);
                PdfPCell cMan = new PdfPCell(pManejo);
                cMan.setBackgroundColor(Color.BLACK);
                cMan.setPadding(4);
                tManejo.addCell(cMan);
                doc.add(tManejo);
            }

            // 3. C.P. Destino y No. Guía
            PdfPTable bloqueGuia = new PdfPTable(1);
            bloqueGuia.setWidthPercentage(100);
            bloqueGuia.setSpacingBefore(8);

            PdfPCell cGuia = new PdfPCell();
            cGuia.setPadding(8);
            Paragraph pCP = new Paragraph("C.P. " + cpDes, fCP);
            pCP.setAlignment(Element.ALIGN_CENTER);
            Paragraph pNumGuia = new Paragraph("GUÍA: " + guia, fNegrita);
            pNumGuia.setAlignment(Element.ALIGN_CENTER);
            cGuia.addElement(pCP);
            cGuia.addElement(pNumGuia);
            bloqueGuia.addCell(cGuia);
            doc.add(bloqueGuia);

            // 4. Dirección Destino
            PdfPTable bloqueDes = new PdfPTable(1);
            bloqueDes.setWidthPercentage(100);
            bloqueDes.setSpacingBefore(8);

            PdfPCell cDes = new PdfPCell();
            cDes.setPadding(8);
            cDes.addElement(new Paragraph("DESTINATARIO:", fTitulo));
            cDes.addElement(new Paragraph(nomDes, fNegrita));
            cDes.addElement(new Paragraph(dirDes, fTexto));
            cDes.addElement(new Paragraph("Tel: " + telfDes, fTexto));
            bloqueDes.addCell(cDes);
            doc.add(bloqueDes);

            // 5. Código de Barras Code 128 (solo contiene el No. Guía)
            PdfContentByte cb = writer.getDirectContent();
            Barcode128 barcode = new Barcode128();
            barcode.setCode(guia);
            barcode.setCodeType(Barcode128.CODE128);
            barcode.setBarHeight(56f);
            barcode.setX(1.3f);

            Image imgCodigo = barcode.createImageWithBarcode(cb, Color.BLACK, Color.BLACK);
            imgCodigo.setAlignment(Element.ALIGN_CENTER);
            imgCodigo.setSpacingBefore(16);
            doc.add(imgCodigo);

            doc.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(archivoPDF);
            }

            return archivoPDF;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Error al generar la etiqueta PDF: " + e.getMessage(),
                    "Error PDF", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
