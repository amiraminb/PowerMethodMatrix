import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.Arrays;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class GUI {

    private JFrame frame;
    private JTextField rowsField;
    private JTextField colsField;
    private JTextField toleranceField;
    private JTextField iterationsField;
    private JTextField eigenCountField;
    private JCheckBox computeAllCheck;
    private JButton buildButton;
    private JButton calculateButton;

    private JPanel matrixContainer;
    private JPanel vectorContainer;
    private JTextField[][] matrixInputs;
    private JTextField[] vectorInputs;
    private JTextArea outputArea;

    public void run() {
        SwingUtilities.invokeLater(this::initUI);
    }

    private void initUI() {
        frame = new JFrame("Power Method Eigenvalue Solver");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(12, 12));

        frame.add(buildConfigPanel(), BorderLayout.NORTH);
        frame.add(buildMatrixPanel(), BorderLayout.CENTER);
        frame.add(buildOutputPanel(), BorderLayout.SOUTH);

        frame.setSize(new Dimension(900, 700));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildConfigPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));

        rowsField = new JTextField("3");
        colsField = new JTextField("3");
        toleranceField = new JTextField("1e-6");
        iterationsField = new JTextField("500");
        eigenCountField = new JTextField("3");
        eigenCountField.setEnabled(false);

        computeAllCheck = new JCheckBox("Compute all eigenvalues (deflation)");
        computeAllCheck.addActionListener(e -> eigenCountField.setEnabled(computeAllCheck.isSelected()));

        buildButton = new JButton("Build Matrix Inputs");
        buildButton.addActionListener(this::handleBuildMatrix);

        calculateButton = new JButton("Calculate");
        calculateButton.addActionListener(this::handleCalculate);

        panel.add(new JLabel("Rows"));
        panel.add(rowsField);
        panel.add(new JLabel("Columns"));
        panel.add(colsField);

        panel.add(new JLabel("Tolerance"));
        panel.add(toleranceField);
        panel.add(new JLabel("Max Iterations"));
        panel.add(iterationsField);

        panel.add(computeAllCheck);
        panel.add(eigenCountField);
        panel.add(buildButton);
        panel.add(calculateButton);

        return panel;
    }

    private JPanel buildMatrixPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        matrixContainer = new JPanel();
        vectorContainer = new JPanel();

        panel.add(new JLabel("Matrix entries"), BorderLayout.NORTH);
        panel.add(new JScrollPane(matrixContainer), BorderLayout.CENTER);

        JPanel vectorWrapper = new JPanel(new BorderLayout());
        vectorWrapper.add(new JLabel("Initial vector (optional, defaults to ones)"), BorderLayout.NORTH);
        vectorWrapper.add(vectorContainer, BorderLayout.CENTER);
        panel.add(vectorWrapper, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        panel.add(new JLabel("Results"), BorderLayout.NORTH);
        panel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(900, 250));
        return panel;
    }

    private void handleBuildMatrix(ActionEvent event) {
        try {
            int rows = parsePositiveInt(rowsField.getText(), "Rows");
            int cols = parsePositiveInt(colsField.getText(), "Columns");
            if (rows != cols) {
                throw new IllegalArgumentException("Matrix must be square for the power method");
            }
            createMatrixInputs(rows, cols);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleCalculate(ActionEvent event) {
        try {
            if (matrixInputs == null) {
                handleBuildMatrix(event);
                if (matrixInputs == null) {
                    return;
                }
            }

            int rows = matrixInputs.length;
            int cols = matrixInputs[0].length;
            double[][] matrix = readMatrix(rows, cols);
            double[] initialVector = readInitialVector(rows);
            double tolerance = parseDouble(toleranceField.getText(), 1e-6, "Tolerance");
            int maxIterations = parsePositiveInt(iterationsField.getText(), "Max Iterations");

            if (computeAllCheck.isSelected()) {
                int eigenCount = parsePositiveInt(eigenCountField.getText(), "Eigenvalue count");
                eigenCount = Math.min(eigenCount, rows);
                ExtendedPowerMethod extendedPowerMethod = new ExtendedPowerMethod(matrix);
                List<PowerMethod.PowerIterationResult> results = extendedPowerMethod.solve(eigenCount, maxIterations, tolerance);
                outputArea.setText(formatMultiple(results));
            } else {
                PowerMethod powerMethod = new PowerMethod(matrix);
                PowerMethod.PowerIterationResult result = powerMethod.solve(initialVector, maxIterations, tolerance);
                outputArea.setText(formatSingle(result));
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void createMatrixInputs(int rows, int cols) {
        matrixContainer.removeAll();
        matrixContainer.setLayout(new GridLayout(rows, cols, 4, 4));
        matrixInputs = new JTextField[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JTextField field = new JTextField("0");
                matrixInputs[i][j] = field;
                matrixContainer.add(field);
            }
        }

        vectorContainer.removeAll();
        vectorContainer.setLayout(new GridLayout(1, rows, 4, 4));
        vectorInputs = new JTextField[rows];
        for (int i = 0; i < rows; i++) {
            JTextField field = new JTextField();
            vectorInputs[i] = field;
            vectorContainer.add(field);
        }

        matrixContainer.revalidate();
        matrixContainer.repaint();
        vectorContainer.revalidate();
        vectorContainer.repaint();
    }

    private double[][] readMatrix(int rows, int cols) {
        double[][] values = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                String text = matrixInputs[i][j].getText();
                try {
                    values[i][j] = Double.parseDouble(text);
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Invalid number at matrix position (" + (i + 1) + ", " + (j + 1) + ")");
                }
            }
        }
        return values;
    }

    private double[] readInitialVector(int size) {
        if (vectorInputs == null) {
            return null;
        }
        double[] values = new double[size];
        boolean hasCustomEntry = false;
        for (int i = 0; i < size; i++) {
            String text = vectorInputs[i].getText().trim();
            if (!text.isEmpty()) {
                try {
                    values[i] = Double.parseDouble(text);
                    hasCustomEntry = true;
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Invalid number at initial vector position " + (i + 1));
                }
            } else {
                values[i] = 1.0;
            }
        }
        return hasCustomEntry ? values : null;
    }

    private int parsePositiveInt(String value, String fieldName) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed <= 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a positive integer");
        }
    }

    private double parseDouble(String value, double defaultValue, String fieldName) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a number");
        }
    }

    private String formatSingle(PowerMethod.PowerIterationResult result) {
        StringBuilder builder = new StringBuilder();
        builder.append("Dominant eigenvalue: ").append(result.getEigenvalue()).append('\n');
        builder.append("Eigenvector: ").append(Arrays.toString(result.getEigenvector())).append('\n');
        builder.append("Iterations: ").append(result.getIterations()).append('\n');
        builder.append("Converged: ").append(result.isConverged());
        return builder.toString();
    }

    private String formatMultiple(List<PowerMethod.PowerIterationResult> results) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            PowerMethod.PowerIterationResult result = results.get(i);
            builder.append("Eigenvalue #").append(i + 1).append(':').append('\n');
            builder.append("  Value: ").append(result.getEigenvalue()).append('\n');
            builder.append("  Eigenvector: ").append(Arrays.toString(result.getEigenvector())).append('\n');
            builder.append("  Iterations: ").append(result.getIterations()).append(" | Converged: ").append(result.isConverged()).append('\n');
            builder.append('\n');
        }
        return builder.toString();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Input error", JOptionPane.ERROR_MESSAGE);
    }
}
