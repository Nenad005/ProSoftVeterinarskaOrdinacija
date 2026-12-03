/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rs.fon.veterinarska.common.components;

import java.awt.Color;
import java.awt.Insets;
import java.awt.Graphics;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author nenad
 */
public class JPlaceholderField extends JTextField {
    private String placeholder = "";
    private boolean keepPlaceholder = true;
    
    public JPlaceholderField(boolean keepPlaceholder) {
       this();
        
       this.keepPlaceholder = keepPlaceholder;
    }
    
    public JPlaceholderField() {
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repaint();
            }
        });
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        repaint();
    }

    @Override
    public String getText() {
        if (keepPlaceholder && super.getText().isEmpty()) return placeholder;
        else return super.getText(); 
    }
    
    

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (getDocument().getLength() > 0 || placeholder.isEmpty()) {
            return;
        }

        Graphics copy = g.create();
        try {
            copy.setColor(Color.GRAY);
            copy.setFont(getFont());

            Insets insets = getInsets();
            int baseline = getBaseline(getWidth(), getHeight());

            copy.clipRect(
                insets.left,
                insets.top,
                Math.max(0, getWidth() - insets.left - insets.right),
                Math.max(0, getHeight() - insets.top - insets.bottom)
            );

            if (baseline >= 0) {
                copy.drawString(placeholder, insets.left, baseline);
            }
        } finally {
            copy.dispose();
        }
    }
}
