import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.text.*;

public class PhoneField extends JPanel {

    /** A country entry: dial code, max digits, and a regex for a valid national number. */
    public static class Country {
        final String name;
        final String dialCode;   // e.g. "+63"
        final int maxDigits;     // longest national number allowed
        final String pattern;    // regex the national number must match

        Country(String name, String dialCode, int maxDigits, String pattern) {
            this.name = name;
            this.dialCode = dialCode;
            this.maxDigits = maxDigits;
            this.pattern = pattern;
        }

        @Override
        public String toString() {
            return name + " (" + dialCode + ")";
        }
    }

    // National number lengths exclude the country code and the leading trunk "0".
    private static final Country[] COUNTRIES = {
        new Country("Philippines",    "+63",  10, "9\\d{9}"),     // mobile: 9XX XXX XXXX
        new Country("United States",  "+1",   10, "[2-9]\\d{9}"),
        new Country("Canada",         "+1",   10, "[2-9]\\d{9}"),
        new Country("United Kingdom", "+44",  10, "\\d{9,10}"),
        new Country("Australia",      "+61",   9, "\\d{9}"),
        new Country("Japan",          "+81",  10, "\\d{9,10}"),
        new Country("South Korea",    "+82",  10, "\\d{9,10}"),
        new Country("China",          "+86",  11, "\\d{11}"),
        new Country("India",          "+91",  10, "[6-9]\\d{9}"),
        new Country("Singapore",      "+65",   8, "[689]\\d{7}"),
        new Country("Malaysia",       "+60",  10, "\\d{9,10}"),
        new Country("Indonesia",      "+62",  12, "\\d{9,12}"),
        new Country("Thailand",       "+66",   9, "\\d{9}"),
        new Country("Vietnam",        "+84",  10, "\\d{9,10}"),
        new Country("Germany",        "+49",  11, "\\d{10,11}"),
        new Country("France",         "+33",   9, "\\d{9}"),
        new Country("UAE",            "+971",  9, "\\d{9}"),
        new Country("Saudi Arabia",   "+966",  9, "\\d{9}"),
    };

    private final JComboBox<Country> countryBox = new JComboBox<>(COUNTRIES);
    private final JTextField numberField = new JTextField(18);

    public PhoneField() {
        super(new BorderLayout(0, 0));

        // The open list shows the full name; the closed box shows just the code
        countryBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (index == -1 && value instanceof Country) {
                    setText(((Country) value).dialCode);
                }
                return this;
            }
        });
        // Keep the closed box narrow while the popup stays wide enough for the names
        countryBox.setPrototypeDisplayValue(new Country("", "+971X", 0, ""));
        countryBox.setUI(new BasicComboBoxUI() {
            @Override
            @SuppressWarnings("unchecked")
            protected ComboPopup createPopup() {
                JComboBox<Object> popupCombo = (JComboBox<Object>) (JComboBox<?>) countryBox;
                return new BasicComboPopup(popupCombo) {
                    @Override
                    protected Rectangle computePopupBounds(int x, int y, int width, int height) {
                        Dimension popupSize = getPreferredSize();
                        return super.computePopupBounds(
                                x, y, Math.max(width, popupSize.width), height);
                    }
                };
            }
        });

        ((AbstractDocument) numberField.getDocument()).setDocumentFilter(new DigitFilter());

        countryBox.addActionListener(e -> {
            // Trim existing input if the new country allows fewer digits
            Country c = getSelectedCountry();
            String text = numberField.getText();
            if (text.length() > c.maxDigits) {
                numberField.setText(text.substring(0, c.maxDigits));
            }
            updateHint();
        });

        Insets textInsets = numberField.getInsets();
        JPanel combinedField = new JPanel(new BorderLayout());
        combinedField.setBorder(numberField.getBorder());
        numberField.setBorder(BorderFactory.createEmptyBorder(
                textInsets.top, textInsets.left, textInsets.bottom, textInsets.right));
        countryBox.setBorder(null);
        countryBox.setBackground(numberField.getBackground());

        Color dividerColor = UIManager.getColor("TextField.shadow");
        if (dividerColor == null) dividerColor = Color.GRAY;
        JPanel selector = new JPanel(new BorderLayout());
        selector.setOpaque(false);
        selector.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, dividerColor));
        selector.add(countryBox, BorderLayout.CENTER);

        combinedField.add(selector, BorderLayout.WEST);
        combinedField.add(numberField, BorderLayout.CENTER);
        add(combinedField, BorderLayout.CENTER);
        updateHint();
    }

    private Country getSelectedCountry() {
        return (Country) countryBox.getSelectedItem();
    }

    private void updateHint() {
        Country c = getSelectedCountry();
        numberField.setToolTipText(c.name + ": up to " + c.maxDigits + " digits after " + c.dialCode);
    }

    /** Accepts digits only, enforces the max length for the selected country. */
    private class DigitFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attrs)
                throws BadLocationException {
            replace(fb, offset, 0, text, attrs);
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            fb.remove(offset, length);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text,
                            AttributeSet attrs) throws BadLocationException {
            if (text == null || text.isEmpty()) {
                fb.replace(offset, length, "", attrs);
                return;
            }
            Country c = getSelectedCountry();

            String raw = text.trim();
            // Handle pasted numbers like "+63 917 123 4567"
            if (raw.startsWith(c.dialCode)) raw = raw.substring(c.dialCode.length());
            String digits = raw.replaceAll("[^0-9]", "");
            // Drop the local trunk zero, e.g. 0917... -> 917...
            if (offset == 0 && digits.startsWith("0")) digits = digits.substring(1);

            int newLength = fb.getDocument().getLength() - length + digits.length();
            if (newLength > c.maxDigits) {
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            fb.replace(offset, length, digits, attrs);
        }
    }

    public boolean isValidNumber() {
        return numberField.getText().matches(getSelectedCountry().pattern);
    }

    /** Full international number, e.g. "+639171234567". */
    public String getNumber() {
        return getSelectedCountry().dialCode + numberField.getText();
    }

    public void clear() {
        numberField.setText("");
    }

    public JTextField getTextField() {
        return numberField;
    }
}
