import javax.swing.*;
import javax.swing.text.*;

public class PhoneField extends JTextField {
    private static final String PREFIX = "+63 ";

    public PhoneField() {
        super(PREFIX, 15);
        ((AbstractDocument) getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                    throws BadLocationException {
                replace(fb, offset, 0, text, attrs);
            }

            @Override
            public void remove(FilterBypass fb, int offset, int length)
                    throws BadLocationException {
                replace(fb, offset, length, "", null);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text,
                                AttributeSet attrs) throws BadLocationException {
                // Never let an edit touch the prefix
                int start = Math.max(offset, PREFIX.length());
                int end = Math.max(offset + length, PREFIX.length());

                String raw = text == null ? "" : text.trim();
                if (raw.startsWith("+63")) raw = raw.substring(3);
                String digits = raw.replaceAll("[^0-9]", "");
                // Allows pasting 09XXXXXXXXX or 639XXXXXXXXX
                if (digits.length() == 12 && digits.startsWith("63")) digits = digits.substring(2);
                if (start == PREFIX.length() && digits.startsWith("0")) digits = digits.substring(1);

                int newLength = fb.getDocument().getLength() - (end - start) + digits.length();
                if (newLength > PREFIX.length() + 10) {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                    return;
                }
                fb.replace(start, end - start, digits, attrs);
            }
        });
    }

    public boolean isValidNumber() {
        return getText().substring(PREFIX.length()).matches("9[0-9]{9}");
    }

    public String getNumber() {
        return "+63" + getText().substring(PREFIX.length());
    }

    public void clear() {
        setText("");
    }
}
