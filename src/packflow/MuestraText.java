/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package packflow;

/**
 *
 * @author Danny
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

public class MuestraText {
    public static void poner(JTextComponent campo, String textoEjemplo) {
        JLabel hint = new JLabel(textoEjemplo);
        hint.setForeground(Color.decode("#90A4AE")); 
        hint.setFont(campo.getFont().deriveFont(Font.ITALIC));
        hint.setBorder(new EmptyBorder(0, 6, 0, 0));

        campo.setLayout(new BorderLayout());
        campo.add(hint, BorderLayout.CENTER);

        Runnable actualizar = () -> hint.setVisible(campo.getDocument().getLength() == 0);
        actualizar.run();

        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizar.run(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizar.run(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizar.run(); }
        });
    }
}
