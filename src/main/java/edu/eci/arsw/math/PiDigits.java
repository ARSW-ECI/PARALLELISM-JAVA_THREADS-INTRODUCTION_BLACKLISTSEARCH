package edu.eci.arsw.math;

/**
 * Utility for extracting hexadecimal digits of PI.
 */
public final class PiDigits {

    private PiDigits() {
    }

    public static byte[] getDigits(int start, int count) {
        if (start < 0) {
            throw new IllegalArgumentException("start must be non-negative");
        }
        if (count < 0) {
            throw new IllegalArgumentException("count must be non-negative");
        }

        byte[] digits = new byte[count];
        for (int i = 0; i < count; i++) {
            digits[i] = (byte) digitAt(start + i);
        }
        return digits;
    }

    private static int digitAt(int position) {
        double x = 4.0 * series(position, 1)
                - 2.0 * series(position, 4)
                - series(position, 5)
                - series(position, 6);
        x = x - Math.floor(x);
        return (int) Math.floor(16.0 * x);
    }

    private static double series(int n, int j) {
        double sum = 0.0;

        for (int k = 0; k <= n; k++) {
            int denominator = 8 * k + j;
            int remainder = powMod(16, n - k, denominator);
            sum += (double) remainder / denominator;
            sum -= Math.floor(sum);
        }

        for (int k = n + 1; ; k++) {
            double term = Math.pow(16.0, n - k) / (8.0 * k + j);
            if (term < 1e-17) {
                break;
            }
            sum += term;
            sum -= Math.floor(sum);
        }

        return sum;
    }

    private static int powMod(int base, int exponent, int modulus) {
        long result = 1;
        long factor = base % modulus;

        for (int e = exponent; e > 0; e >>= 1) {
            if ((e & 1) == 1) {
                result = (result * factor) % modulus;
            }
            factor = (factor * factor) % modulus;
        }

        return (int) result;
    }
}
