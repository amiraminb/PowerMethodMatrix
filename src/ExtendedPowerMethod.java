import java.util.ArrayList;
import java.util.List;

public class ExtendedPowerMethod {

    private final double[][] matrix;
    private final int size;

    public ExtendedPowerMethod(double[][] matrix) {
        PowerMethod.validateSquare(matrix);
        this.matrix = PowerMethod.copyMatrix(matrix);
        this.size = matrix.length;
    }

    public List<PowerMethod.PowerIterationResult> solve(int eigenCount, int maxIterations, double tolerance) {
        if (eigenCount <= 0 || eigenCount > size) {
            throw new IllegalArgumentException("eigenCount must be between 1 and " + size);
        }
        double[][] workingMatrix = PowerMethod.copyMatrix(matrix);
        List<PowerMethod.PowerIterationResult> results = new ArrayList<>();
        double[] initialVector = null;

        for (int i = 0; i < eigenCount; i++) {
            PowerMethod solver = new PowerMethod(workingMatrix);
            PowerMethod.PowerIterationResult result = solver.solve(initialVector, maxIterations, tolerance);
            results.add(result);

            workingMatrix = deflate(workingMatrix, result.getEigenvalue(), result.getEigenvector());
            initialVector = result.getEigenvector();
        }

        return results;
    }

    private double[][] deflate(double[][] currentMatrix, double eigenvalue, double[] eigenvector) {
        double[][] updated = PowerMethod.copyMatrix(currentMatrix);
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                updated[i][j] -= eigenvalue * eigenvector[i] * eigenvector[j];
            }
        }
        return updated;
    }
}
