# Power Method Matrix

Swing-based desktop tool to compute eigenvalues and eigenvectors using the power method with optional deflation to approximate multiple eigenpairs.

## Features
- Interactive matrix entry with optional custom initial vector.
- Configurable tolerance and iteration cap.
- Dominant eigenpair computation, plus optional deflation to step through additional eigenvalues.
- Input validation with clear error feedback.

## Requirements
- Java 11+ (JDK). Install from your preferred distribution.

## Build & Run
```bash
# Compile
javac -d bin src/*.java

# Launch
java -cp bin MainClass
```

## Usage
1. Choose matrix size (square matrices only) and click **Build Matrix Inputs**.
2. Enter matrix entries (row-major). Optionally set an initial vector; leave blank for ones.
3. Set tolerance and max iterations.
4. To compute multiple eigenvalues, check **Compute all eigenvalues (deflation)** and set how many to compute (≤ size).
5. Click **Calculate** to view results.

## Notes
- Deflation uses a simple rank-1 update; results assume a well-conditioned matrix and distinct eigenvalues.
- If the GUI appears off-screen, it recenters on launch (`MainClass`).
