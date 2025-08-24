package calculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

public class ScientficCalculator extends JFrame implements ActionListener {

    private JTextField textField;
    private String operator = null;
    private double num1 = 0.0, num2 = 0.0, result = 0.0;

    // Number and basic buttons
    private final JButton[] numberButtons = new JButton[10];
    private JButton addBtn, subBtn, mulBtn, divBtn, decBtn, eqBtn, clrBtn, delBtn, signBtn;

    // Scientific buttons
    private JButton sqrtBtn, squareBtn, sinBtn, cosBtn, tanBtn, logBtn, powBtn, piBtn;

    // Mode toggle
    private JToggleButton modeToggle; // DEG/RAD
    private boolean isDegrees = true; // default degrees

    private static final DecimalFormat DF = new DecimalFormat("#.##########"); // up to 10 dp

    public ScientficCalculator() {
        // Frame setup
        setTitle("Scientific Calculator");
        setSize(460, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        // Display field
        textField = new JTextField();
        textField.setBounds(20, 20, 410, 60);
        textField.setFont(new Font("Arial", Font.BOLD, 24));
        textField.setHorizontalAlignment(JTextField.RIGHT);
        textField.setEditable(false);
        add(textField);

        // Mode toggle
        modeToggle = new JToggleButton("DEG");
        modeToggle.setBounds(20, 90, 80, 35);
        modeToggle.setFont(new Font("Arial", Font.BOLD, 14));
        modeToggle.addActionListener(e -> {
            isDegrees = !modeToggle.isSelected(); // selected => RAD
            modeToggle.setText(modeToggle.isSelected() ? "RAD" : "DEG");
            modeToggle.setToolTipText(modeToggle.isSelected() ? "Radians mode" : "Degrees mode");
        });
        add(modeToggle);

        // Initialize function buttons
        addBtn = mkBtn("+");
        subBtn = mkBtn("-");
        mulBtn = mkBtn("*");
        divBtn = mkBtn("/");
        decBtn = mkBtn(".");
        eqBtn  = mkBtn("=");
        clrBtn = mkBtn("C");
        delBtn = mkBtn("Del");
        signBtn = mkBtn("±");

        sqrtBtn = mkBtn("√");
        squareBtn = mkBtn("x²");
        sinBtn = mkBtn("sin");
        cosBtn = mkBtn("cos");
        tanBtn = mkBtn("tan");
        logBtn = mkBtn("log");
        powBtn = mkBtn("x^y");
        piBtn  = mkBtn("π");

        // Number buttons
        for (int i = 0; i < 10; i++) {
            numberButtons[i] = mkBtn(String.valueOf(i));
        }

        // Panels
        JPanel sciPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        sciPanel.setBounds(20, 135, 410, 95);
        sciPanel.add(sinBtn);
        sciPanel.add(cosBtn);
        sciPanel.add(tanBtn);
        sciPanel.add(logBtn);
        sciPanel.add(powBtn);
        sciPanel.add(sqrtBtn);
        sciPanel.add(squareBtn);
        sciPanel.add(piBtn);
        sciPanel.add(signBtn);
        sciPanel.add(clrBtn);
        add(sciPanel);

        JPanel panel = new JPanel(new GridLayout(4, 4, 10, 10));
        panel.setBounds(20, 240, 410, 280);

        // Row-wise: 7 8 9 /
        panel.add(numberButtons[7]);
        panel.add(numberButtons[8]);
        panel.add(numberButtons[9]);
        panel.add(divBtn);

        // 4 5 6 *
        panel.add(numberButtons[4]);
        panel.add(numberButtons[5]);
        panel.add(numberButtons[6]);
        panel.add(mulBtn);

        // 1 2 3 -
        panel.add(numberButtons[1]);
        panel.add(numberButtons[2]);
        panel.add(numberButtons[3]);
        panel.add(subBtn);

        // 0 . = +
        panel.add(numberButtons[0]);
        panel.add(decBtn);
        panel.add(eqBtn);
        panel.add(addBtn);

        add(panel);

        delBtn.setBounds(20, 530, 410, 50);
        add(delBtn);

        // Listeners
        JButton[] functionButtons = {addBtn, subBtn, mulBtn, divBtn, decBtn, eqBtn, clrBtn, delBtn,
                sqrtBtn, squareBtn, sinBtn, cosBtn, tanBtn, logBtn, powBtn, piBtn, signBtn};
        for (JButton b : functionButtons) b.addActionListener(this);
        for (JButton b : numberButtons) b.addActionListener(this);
    }

    private JButton mkBtn(String txt) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setFocusable(false);
        return b;
    }

    // Helpers
    private double readDisplayOrZero() {
        String t = textField.getText().trim();
        if (t.isEmpty() || t.equals(".")) return 0.0;
        return Double.parseDouble(t);
    }

    private void showResult(double v) {
        // Tidy up -0.0 and tiny rounding artifacts
        if (Math.abs(v) < 1e-12) v = 0.0;
        textField.setText(DF.format(v));
    }

    private Double toRadiansIfNeeded(double x) {
        return isDegrees ? Math.toRadians(x) : x;
    }

    private boolean isTanUndefined(double radians) {
        // tan undefined when cos ~ 0
        return Math.abs(Math.cos(radians)) < 1e-12;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // Numbers
        for (int i = 0; i < 10; i++) {
            if (e.getSource() == numberButtons[i]) {
                textField.setText(textField.getText().concat(String.valueOf(i)));
                return;
            }
        }

        if (e.getSource() == decBtn) {
            if (!textField.getText().contains(".")) {
                textField.setText(textField.getText().isEmpty() ? "0." : textField.getText().concat("."));
            }
            return;
        }

        if (e.getSource() == signBtn) {
            String t = textField.getText().trim();
            if (t.startsWith("-")) textField.setText(t.substring(1));
            else if (!t.isEmpty()) textField.setText("-" + t);
            return;
        }

        if (e.getSource() == piBtn) {
            showResult(Math.PI);
            return;
        }

        // Binary operators: + - * / ^ (x^y)
        if (e.getSource() == addBtn || e.getSource() == subBtn ||
                e.getSource() == mulBtn || e.getSource() == divBtn || e.getSource() == powBtn) {

            num1 = readDisplayOrZero();
            operator = (e.getSource() == addBtn) ? "+" :
                    (e.getSource() == subBtn) ? "-" :
                            (e.getSource() == mulBtn) ? "*" :
                                    (e.getSource() == divBtn) ? "/" : "pow";
            textField.setText("");
            return;
        }

        if (e.getSource() == eqBtn) {
            if (operator == null) return;
            if (textField.getText().isEmpty()) num2 = 0.0;
            else num2 = readDisplayOrZero();

            try {
                switch (operator) {
                    case "+" -> result = num1 + num2;
                    case "-" -> result = num1 - num2;
                    case "*" -> result = num1 * num2;
                    case "/" -> {
                        if (Math.abs(num2) < 1e-12) { textField.setText("Error"); operator = null; return; }
                        result = num1 / num2;
                    }
                    case "pow" -> result = Math.pow(num1, num2);
                }
                showResult(result);
                num1 = result;
            } catch (Exception ex) {
                textField.setText("Error");
            } finally {
                operator = null;
            }
            return;
        }

        // Unary scientific ops
        if (e.getSource() == sqrtBtn) {
            double x = readDisplayOrZero();
            if (x < 0) { textField.setText("Error"); return; }
            showResult(Math.sqrt(x));
            return;
        }

        if (e.getSource() == squareBtn) {
            double x = readDisplayOrZero();
            showResult(x * x);
            return;
        }

        if (e.getSource() == logBtn) {
            double x = readDisplayOrZero();
            if (x <= 0) { textField.setText("Error"); return; }
            showResult(Math.log10(x));
            return;
        }

        if (e.getSource() == sinBtn) {
            double x = readDisplayOrZero();
            double r = toRadiansIfNeeded(x);
            showResult(Math.sin(r));
            return;
        }

        if (e.getSource() == cosBtn) {
            double x = readDisplayOrZero();
            double r = toRadiansIfNeeded(x);
            showResult(Math.cos(r));
            return;
        }

        if (e.getSource() == tanBtn) {
            double x = readDisplayOrZero();
            double r = toRadiansIfNeeded(x);
            if (isTanUndefined(r)) { textField.setText("Undefined"); return; }
            showResult(Math.tan(r));
            return;
        }

        if (e.getSource() == clrBtn) {
            textField.setText("");
            operator = null;
            num1 = num2 = result = 0.0;
            return;
        }

        if (e.getSource() == delBtn) {
            String str = textField.getText();
            if (!str.isEmpty()) textField.setText(str.substring(0, str.length() - 1));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ScientficCalculator().setVisible(true));
    }
}
