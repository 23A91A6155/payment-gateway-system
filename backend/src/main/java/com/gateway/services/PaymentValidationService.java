/*package com.gateway.services;

import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.regex.Pattern;

@Service
public class PaymentValidationService {

    // Simple UPI VPA regex: name@bank
    private static final Pattern VPA_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._-]+@[a-zA-Z0-9]+$");

    public void validateUpi(String vpa) {
        if (vpa == null || !VPA_PATTERN.matcher(vpa).matches()) {
            throw new IllegalArgumentException("Invalid UPI VPA format");
        }
    }

    public void validateCard(String cardNumber, String expiry) {
        if (cardNumber == null || !isValidLuhn(cardNumber)) {
            throw new IllegalArgumentException("Invalid card number");
        }

        if (expiry == null || !isValidExpiry(expiry)) {
            throw new IllegalArgumentException("Card expiry is invalid or in the past");
        }

        // Card network detection (basic)
        String network = detectCardNetwork(cardNumber);
        if (network.equals("UNKNOWN")) {
            throw new IllegalArgumentException("Unsupported card network");
        }
    }

    // Luhn algorithm
    private boolean isValidLuhn(String number) {
        int sum = 0;
        boolean alternate = false;

        for (int i = number.length() - 1; i >= 0; i--) {
            char c = number.charAt(i);
            if (!Character.isDigit(c)) return false;

            int n = c - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    // Expiry format: MM/YY or MM/YYYY
    private boolean isValidExpiry(String expiry) {
        try {
            String[] parts = expiry.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt(parts[1]);
            if (year < 100) {
                year += 2000; // convert YY to YYYY
            }

            YearMonth exp = YearMonth.of(year, month);
            YearMonth now = YearMonth.now();

            return !exp.isBefore(now);
        } catch (Exception e) {
            return false;
        }
    }

    private String detectCardNetwork(String cardNumber) {
        if (cardNumber.startsWith("4")) return "VISA";
        if (cardNumber.startsWith("5")) return "MASTERCARD";
        if (cardNumber.startsWith("3")) return "AMEX";
        return "UNKNOWN";
    }
}*/

package com.gateway.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.regex.Pattern;

@Service
public class PaymentValidationService {

    private static final Pattern UPI_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._-]+@[a-zA-Z0-9]+$");

    public void validateUpi(String vpa) {
        if (vpa == null || !UPI_PATTERN.matcher(vpa).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid UPI ID format"
            );
        }
    }

    public void validateCard(String cardNumber, String expiry) {
        if (cardNumber == null || !isValidLuhn(cardNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid card number"
            );
        }

        if (expiry == null || !isValidExpiry(expiry)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Card expiry date is invalid or in the past"
            );
        }
    }

    // Luhn algorithm check
    private boolean isValidLuhn(String number) {
        int sum = 0;
        boolean alternate = false;

        for (int i = number.length() - 1; i >= 0; i--) {
            int n = Integer.parseInt(number.substring(i, i + 1));
            if (alternate) {
                n *= 2;
                if (n > 9) {
                    n = (n % 10) + 1;
                }
            }
            sum += n;
            alternate = !alternate;
        }
        return (sum % 10 == 0);
    }

    private boolean isValidExpiry(String expiry) {
        // Expecting MM/YY
        try {
            String[] parts = expiry.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = Integer.parseInt("20" + parts[1]);

            if (month < 1 || month > 12) return false;

            YearMonth exp = YearMonth.of(year, month);
            YearMonth now = YearMonth.now();

            return !exp.isBefore(now);
        } catch (Exception e) {
            return false;
        }
    }
}