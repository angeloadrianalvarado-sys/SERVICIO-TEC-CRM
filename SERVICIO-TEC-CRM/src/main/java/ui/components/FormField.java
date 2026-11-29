package ui.components;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import ui.theme.DesignTokens;

/**
 * Campo de formulario accesible con etiqueta visible, validación on-blur y error inline.
 */
public class FormField extends JPanel {

    private final JLabel lblTitle;
    private final JLabel lblError;
    private final JTextField inputField;
    private boolean focused = false;
    private boolean hasError = false;
    private Function<String, String> validator;

    public FormField(String label, String placeholderHint) {
        setOpaque(false);
        setLayout(new BorderLayout(0, DesignTokens.SPACE_4));

        lblTitle = new JLabel(label);
        lblTitle.setFont(DesignTokens.FONT_BODY_BOLD);
        lblTitle.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);

        inputField = new JTextField();
        inputField.setFont(DesignTokens.FONT_BODY);
        inputField.setForeground(DesignTokens.COLOR_TEXT_PRIMARY);
        inputField.setCaretColor(DesignTokens.COLOR_PRIMARY);
        inputField.setOpaque(false);
        inputField.setBorder(DesignTokens.emptyPadding(DesignTokens.SPACE_8, DesignTokens.SPACE_12, DesignTokens.SPACE_8, DesignTokens.SPACE_12));
        if (placeholderHint != null && !placeholderHint.isEmpty()) {
            inputField.setToolTipText(placeholderHint);
        }

        JPanel inputContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Shape rect = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, DesignTokens.RADIUS_SM, DesignTokens.RADIUS_SM);
                g2.setColor(inputField.isEditable() ? DesignTokens.COLOR_SURFACE : DesignTokens.SLATE_100);
                g2.fill(rect);

                Color borderCol = hasError ? DesignTokens.DANGER_SOLID : (focused ? DesignTokens.COLOR_BORDER_FOCUS : DesignTokens.COLOR_BORDER_INPUT);
                g2.setColor(borderCol);
                g2.setStroke(new BasicStroke(focused || hasError ? 1.8f : 1f));
                g2.draw(rect);
                g2.dispose();
            }
        };
        inputContainer.setOpaque(false);
        inputContainer.setPreferredSize(new Dimension(220, DesignTokens.INPUT_HEIGHT));
        inputContainer.add(inputField, BorderLayout.CENTER);

        lblError = new JLabel(" ");
        lblError.setFont(DesignTokens.FONT_SMALL);
        lblError.setForeground(DesignTokens.DANGER_SOLID);

        inputField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                inputContainer.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                if (validator != null) {
                    validateField();
                }
                inputContainer.repaint();
            }
        });

        inputField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { if (hasError) clearError(); }
            @Override
            public void removeUpdate(DocumentEvent e) { if (hasError) clearError(); }
            @Override
            public void changedUpdate(DocumentEvent e) { if (hasError) clearError(); }
        });

        add(lblTitle, BorderLayout.NORTH);
        add(inputContainer, BorderLayout.CENTER);
        add(lblError, BorderLayout.SOUTH);
    }

    public void setValidator(Function<String, String> validator) {
        this.validator = validator;
    }

    public boolean validateField() {
        if (validator == null) {
            clearError();
            return true;
        }
        String err = validator.apply(getText());
        setError(err);
        return err == null;
    }

    public String getText() {
        return inputField.getText().trim();
    }

    public void setText(String value) {
        inputField.setText(value != null ? value : "");
        clearError();
    }

    public void setError(String message) {
        hasError = (message != null && !message.isBlank());
        lblError.setText(hasError ? message : " ");
        repaint();
    }

    public void clearError() {
        setError(null);
    }

    public JTextField getTextField() {
        return inputField;
    }

    public void focusInput() {
        inputField.requestFocusInWindow();
    }
}
