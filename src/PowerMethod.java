import java.util.Arrays;

public class PowerMethod {

    private final double[][] matrix;
    private final int size;

    public PowerMethod(double[][] matrix) {
        validateSquare(matrix);
        this.size = matrix.length;
        this.matrix = copyMatrix(matrix);
    }

    public PowerIterationResult solve(double[] initialVector, int maxIterations, double tolerance) {
        if (maxIterations <= 0) {
            throw new IllegalArgumentException("maxIterations must be positive");
        }
        if (tolerance <= 0) {
            throw new IllegalArgumentException("tolerance must be positive");
        }

        double[] vector = initialVector == null ? defaultInitialVector() : Arrays.copyOf(initialVector, size);
        if (vector.length != size) {
            throw new IllegalArgumentException("Initial vector length must match matrix size");
        }

        normalize(vector);

        double[] multiplied = new double[size];
        double[] nextVector = new double[size];
        double previousEigenvalue = 0.0;
        boolean converged = false;
        int iteration = 0;

        double eigenvalue = previousEigenvalue;
        for (int currentIteration = 1; currentIteration <= maxIterations; currentIteration++) {
            multiply(matrix, vector, multiplied);
            eigenvalue = rayleighQuotient(vector, multiplied);

            double norm = l2Norm(multiplied);
            if (norm == 0) {
                throw new IllegalStateException("Encountered zero vector during iteration; matrix may be singular.");
            }
            for (int i = 0; i < size; i++) {
                nextVector[i] = multiplied[i] / norm;
            }

            iteration = currentIteration;
            if (Math.abs(eigenvalue - previousEigenvalue) <= tolerance) {
                converged = true;
                System.arraycopy(nextVector, 0, vector, 0, size);
                break;
            }

            previousEigenvalue = eigenvalue;
            System.arraycopy(nextVector, 0, vector, 0, size);
        }

        double[] finalVector = Arrays.copyOf(vector, size);
        double[] temp = new double[size];
        double finalEigenvalue = rayleighQuotient(finalVector, multiply(matrix, finalVector, temp));

        return new PowerIterationResult(finalEigenvalue, finalVector, iteration, converged);
    }

    private double[] defaultInitialVector() {
        double[] vector = new double[size];
        Arrays.fill(vector, 1.0);
        return vector;
    }

    private static void normalize(double[] vector) {
        double norm = l2Norm(vector);
        if (norm == 0) {
            throw new IllegalArgumentException("Initial vector cannot be all zeros");
        }
        for (int i = 0; i < vector.length; i++) {
            vector[i] /= norm;
        }
    }

    private static double l2Norm(double[] vector) {
        double sum = 0.0;
        for (double v : vector) {
            sum += v * v;
        }
        return Math.sqrt(sum);
    }

    private static double rayleighQuotient(double[] vector, double[] multiplied) {
        double numerator = 0.0;
        double denominator = 0.0;
        for (int i = 0; i < vector.length; i++) {
            numerator += vector[i] * multiplied[i];
            denominator += vector[i] * vector[i];
        }
        if (denominator == 0) {
            throw new IllegalStateException("Division by zero computing Rayleigh quotient");
        }
        return numerator / denominator;
    }

    private static double[] multiply(double[][] matrix, double[] vector, double[] target) {
        Arrays.fill(target, 0.0);
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < vector.length; j++) {
                target[i] += matrix[i][j] * vector[j];
            }
        }
        return target;
    }

    public static double[][] copyMatrix(double[][] source) {
        double[][] copy = new double[source.length][source.length];
        for (int i = 0; i < source.length; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, source[i].length);
        }
        return copy;
    }

    public static void validateSquare(double[][] matrix) {
        if (matrix == null || matrix.length == 0) {
            throw new IllegalArgumentException("Matrix must not be null or empty");
        }
        int size = matrix.length;
        for (double[] row : matrix) {
            if (row.length != size) {
                throw new IllegalArgumentException("Matrix must be square");
            }
        }
    }

    public static final class PowerIterationResult {
        private final double eigenvalue;
        private final double[] eigenvector;
        private final int iterations;
        private final boolean converged;

        public PowerIterationResult(double eigenvalue, double[] eigenvector, int iterations, boolean converged) {
            this.eigenvalue = eigenvalue;
            this.eigenvector = Arrays.copyOf(eigenvector, eigenvector.length);
            this.iterations = iterations;
            this.converged = converged;
        }

        public double getEigenvalue() {
            return eigenvalue;
        }

        public double[] getEigenvector() {
            return Arrays.copyOf(eigenvector, eigenvector.length);
        }

        public int getIterations() {
            return iterations;
        }

        public boolean isConverged() {
            return converged;
        }
    }
}
