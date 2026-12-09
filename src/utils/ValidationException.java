package utils;

/**
 * CUSTOM EXCEPTION
 * Exception khusus yang dilempar ketika input pesanan tidak memenuhi aturan validasi bisnis
 * (misalnya nama kosong, nomor WA kurang dari 10 digit, harga <= 0, atau DP melebihi total tagihan).
 */
public class ValidationException extends Exception {
    public ValidationException(String message) {
        super(message);
    }
}
