import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class CalculadoraEletrostatica implements ActionListener {

    JFrame frame;
    JButton calcularBtn, resetBtn;
    JTextField c1Input, c2Input, c3Input, distanciaInput;
    JTextField forca12Output, forca13Output, forcaOutput;
    Double c1, c2, c3, distancia;

    static final double K = 8.99e9; // Constante eletrostática
    String forcaDescricao;

    CalculadoraEletrostatica() {
        frame = new JFrame("Calculadora de Força Eletrostática");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLayout(null);

        // Labels e inputs de cargas
        JLabel c1Label = createLabel("Carga 1 (µC):", 40, 20, 150, 30);
        c1Input = createTextField("", 150, 20, 80, 30, true, true);

        JLabel c2Label = createLabel("Carga 2 (µC):", 260, 20, 150, 30);
        c2Input = createTextField("", 350, 20, 80, 30, true, true);

        JLabel c3Label = createLabel("Carga 3 (µC):", 40, 60, 150, 30);
        c3Input = createTextField("", 150, 60, 80, 30, true, true);

        // Distância entre partículas
        JLabel distanciaLabel = createLabel("Distância d (m):", 40, 100, 150, 30);
        distanciaInput = createTextField("", 150, 100, 80, 30, true, true);

        // Botão Calcular
        calcularBtn = new JButton("Calcular");
        calcularBtn.setBounds(300, 100, 120, 30);
        calcularBtn.addActionListener(this);
        calcularBtn.setFocusable(false);

        // Saídas
        forca12Output = createTextField("F12: ", 40, 160, 400, 30, false, false);
        forca13Output = createTextField("F13: ", 40, 200, 400, 30, false, false);
        forcaDescricao = "Força resultante sobre P1 (N): ";
        forcaOutput = createTextField(forcaDescricao, 40, 240, 400, 30, false, false);

        // Botão Reset
        resetBtn = new JButton("Reset");
        resetBtn.setBounds(200, 300, 80, 30);
        resetBtn.addActionListener(this);
        resetBtn.setFocusable(false);


        frame.add(c1Label); frame.add(c1Input);
        frame.add(c2Label); frame.add(c2Input);
        frame.add(c3Label); frame.add(c3Input);
        frame.add(distanciaLabel); frame.add(distanciaInput);
        frame.add(calcularBtn);
        frame.add(forca12Output);
        frame.add(forca13Output);
        frame.add(forcaOutput);
        frame.add(resetBtn);

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new CalculadoraEletrostatica();
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == calcularBtn) {
            try {
                // Entrada de dados
                c1 = Double.parseDouble(c1Input.getText());
                c2 = Double.parseDouble(c2Input.getText());
                c3 = Double.parseDouble(c3Input.getText());
                distancia = Double.parseDouble(distanciaInput.getText());

                // Restrições de carga
                if (!isInRange(c1, -50, 50) || !isInRange(c2, -50, 50) || !isInRange(c3, -50, 50)) {
                    errorMsg("As cargas devem estar entre -50 µC e 50 µC.", "Erro de entrada");
                    return;
                }

                // Restrições de distância
                if (!isInRange(distancia, 0.1, 100)) {
                    errorMsg("A distância deve estar entre 0.1m e 100m.", "Erro de entrada");
                    return;
                }

                // Conversão
                double q1 = c1 * 1e-6;
                double q2 = c2 * 1e-6;
                double q3 = c3 * 1e-6;

                // Posições automáticas para triângulo equilátero
                double x1 = 0, y1 = 0;
                double x2 = distancia, y2 = 0;
                double x3 = distancia / 2.0;
                double y3 = (Math.sqrt(3) / 2.0) * distancia;

                // Forças sobre P1
                double[] f12 = calcularForca(q1, q2, x1, y1, x2, y2);
                double[] f13 = calcularForca(q1, q3, x1, y1, x3, y3);

                double fx = f12[0] + f13[0];
                double fy = f12[1] + f13[1];

                double forca12 = Math.sqrt(f12[0] * f12[0] + f12[1] * f12[1]);
                double forca13 = Math.sqrt(f13[0] * f13[0] + f13[1] * f13[1]);
                double forcaResultante = Math.sqrt(fx * fx + fy * fy);


                forca12Output.setText(String.format("F12: %.4e N", forca12));
                forca13Output.setText(String.format("F13: %.4e N", forca13));
                forcaOutput.setText(forcaDescricao + String.format("%.4e N", forcaResultante));

            } catch (NumberFormatException ex) {
                errorMsg("Por favor, insira valores numéricos válidos.", "Erro de entrada");
            }
        }

        if (e.getSource() == resetBtn) {
            c1Input.setText(""); c2Input.setText(""); c3Input.setText("");
            distanciaInput.setText("");
            forca12Output.setText("");
            forca13Output.setText("");
            forcaOutput.setText("");
        }
    }

    private double[] calcularForca(double q1, double q2, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (distancia == 0) return new double[]{0, 0};

        double forca = K * Math.abs(q1 * q2) / (distancia * distancia);
        double fx = forca * (dx / distancia);
        double fy = forca * (dy / distancia);

        return new double[]{fx, fy};
    }

    private boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    private JTextField createTextField(String label, int x, int y, int w, int h, boolean edit, boolean focus) {
        JTextField textField = new JTextField(label);
        textField.setBounds(x, y, w, h);
        textField.setEditable(edit);
        textField.setFocusable(focus);
        return textField;
    }

    private JLabel createLabel(String label, int x, int y, int w, int h) {
        JLabel labelText = new JLabel(label);
        labelText.setBounds(x, y, w, h);
        return labelText;
    }

    private void errorMsg(String msg, String title) {
        JOptionPane.showMessageDialog(null, msg, title, JOptionPane.ERROR_MESSAGE);
    }
}

