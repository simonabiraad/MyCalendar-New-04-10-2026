package com.example.mycalendar2026sar;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CurrencyFormatter {

    public static boolean isUsdOrEur(String currency) {
        if (currency == null || currency.trim().isEmpty()) return true;
        String c = currency.trim().toUpperCase(Locale.US);
        return c.equals("USD") || c.equals("EUR");
    }

    /**
     * Formats USD or EUR double amount for display with comma thousands separators and exactly two decimal places.
     * Examples: 100 -> "100.00", 1000 -> "1,000.00", 1000000 -> "1,000,000.00"
     */
    public static String formatUsdEurAmount(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);
        return formatter.format(amount);
    }

    /**
     * Formats a raw double amount for display.
     * For USD/EUR, uses comma thousands separator and two decimal places.
     * For LBP and other currencies, uses existing period thousands separator format.
     */
    public static String formatRawAmount(double amount, String currency) {
        if (isUsdOrEur(currency)) {
            return formatUsdEurAmount(amount);
        } else {
            return formatLbpAmount(amount);
        }
    }

    public static String formatRawAmount(double amount) {
        return formatRawAmount(amount, "USD");
    }

    public static String formatLbpAmount(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        if (amount == (long) amount) {
            DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
            return formatter.format((long) amount);
        } else {
            DecimalFormatSymbols decSymbols = new DecimalFormatSymbols(Locale.US);
            decSymbols.setGroupingSeparator('.');
            decSymbols.setDecimalSeparator(',');
            DecimalFormat formatter = new DecimalFormat("#,##0.##", decSymbols);
            return formatter.format(amount);
        }
    }

    public static String formatAmount(double amount, String currency) {
        String curr = (currency != null && !currency.trim().isEmpty()) ? currency.trim() : "USD";
        if (isUsdOrEur(curr)) {
            return formatUsdEurAmount(amount) + " " + curr;
        } else if ("LBP".equalsIgnoreCase(curr)) {
            return formatLbpAmount(amount) + " LBP";
        } else {
            return formatRawAmount(amount, curr) + " " + curr;
        }
    }

    public static String formatLiveText(String input, String currency) {
        if (input == null || input.isEmpty()) return "";

        if (isUsdOrEur(currency)) {
            String clean = input.replaceAll("[^0-9.]", "");
            if (clean.isEmpty()) return "";

            String intPart;
            String decPart = "";
            if (clean.contains(".")) {
                int dotIdx = clean.indexOf('.');
                intPart = clean.substring(0, dotIdx).replaceAll("[^0-9]", "");
                String afterDot = clean.substring(dotIdx + 1).replaceAll("[^0-9]", "");
                if (afterDot.length() > 2) {
                    afterDot = afterDot.substring(0, 2);
                }
                decPart = "." + afterDot;
            } else {
                intPart = clean.replaceAll("[^0-9]", "");
            }
            String formattedInt = formatDigitsWithComma(intPart);
            return formattedInt + decPart;
        } else {
            String clean = input.replaceAll("[^0-9,.]", "");
            if (clean.isEmpty()) return "";

            String intPart;
            String decPart = "";

            if (clean.contains(",")) {
                int commaIdx = clean.indexOf(',');
                intPart = clean.substring(0, commaIdx).replaceAll("[^0-9]", "");
                decPart = "," + clean.substring(commaIdx + 1).replaceAll("[^0-9]", "");
            } else if (clean.contains(".") && clean.lastIndexOf('.') != clean.indexOf('.')) {
                intPart = clean.replaceAll("[^0-9]", "");
            } else if (clean.contains(".")) {
                int dotIdx = clean.indexOf('.');
                String afterDot = clean.substring(dotIdx + 1);
                if (afterDot.length() <= 2) {
                    intPart = clean.substring(0, dotIdx).replaceAll("[^0-9]", "");
                    decPart = "." + afterDot;
                } else {
                    intPart = clean.replaceAll("[^0-9]", "");
                }
            } else {
                intPart = clean.replaceAll("[^0-9]", "");
            }

            String formattedInt = formatDigitsWithPeriod(intPart);
            return formattedInt + decPart;
        }
    }

    public static String formatLiveText(String input) {
        return formatLiveText(input, "USD");
    }

    /**
     * Safely parses formatted amount strings containing comma or period thousands separators.
     * Examples: "1,000.00" -> 1000.0, "10,000.00" -> 10000.0, "1,000,000.00" -> 1000000.0,
     * "1.000" -> 1000.0, "250.000.000" -> 250000000.0, "10.000,50" -> 10000.50
     */
    public static double parseAmount(String input) {
        if (input == null || input.trim().isEmpty()) return 0.0;
        String str = input.trim();

        str = str.replaceAll("[^0-9,.]", "");
        if (str.isEmpty()) return 0.0;

        if (str.contains(",") && str.contains(".")) {
            if (str.indexOf(',') < str.indexOf('.')) {
                // USD/EUR style: 1,000.50 -> remove commas
                str = str.replace(",", "");
            } else {
                // LBP style: 1.000,50 -> remove dots, replace comma with dot
                str = str.replace(".", "").replace(",", ".");
            }
        } else if (str.contains(",")) {
            // Only commas present
            int lastComma = str.lastIndexOf(',');
            if (str.length() - lastComma - 1 == 3 && str.indexOf(',') == lastComma) {
                // 1,000 format (thousands separator)
                str = str.replace(",", "");
            } else if (str.indexOf(',') != lastComma) {
                // Multiple commas like 1,000,000
                str = str.replace(",", "");
            } else {
                // 10,50 format (decimal comma)
                str = str.replace(",", ".");
            }
        } else if (str.contains(".")) {
            // Only dots present
            int firstDot = str.indexOf('.');
            int lastDot = str.lastIndexOf('.');
            if (firstDot != lastDot) {
                // Multiple dots like 1.000.000
                str = str.replace(".", "");
            } else {
                String afterDot = str.substring(firstDot + 1);
                if (afterDot.length() == 3) {
                    // 1.000 format (thousands separator)
                    str = str.replace(".", "");
                }
            }
        }

        try {
            return Double.parseDouble(str);
        } catch (Exception e) {
            return 0.0;
        }
    }

    public static void addAmountTextWatcher(final EditText editText, final String currency) {
        if (editText == null) return;

        editText.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (input.equals(current)) return;

                int selectionStart = editText.getSelectionStart();
                int originalLength = input.length();

                String formatted = formatLiveText(input, currency);
                if (formatted.isEmpty() && input.isEmpty()) {
                    current = "";
                    return;
                }

                current = formatted;
                editText.setText(formatted);

                int newLength = formatted.length();
                int newCursor = selectionStart + (newLength - originalLength);
                if (newCursor < 0) newCursor = 0;
                if (newCursor > formatted.length()) newCursor = formatted.length();
                editText.setSelection(newCursor);
            }
        });
    }

    public static void addAmountTextWatcher(final EditText editText) {
        addAmountTextWatcher(editText, "USD");
    }

    private static String formatDigitsWithComma(String digits) {
        if (digits == null || digits.isEmpty()) return "";
        try {
            long val = Long.parseLong(digits);
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            symbols.setGroupingSeparator(',');
            DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
            return formatter.format(val);
        } catch (NumberFormatException e) {
            return formatHugeDigits(digits, ',');
        }
    }

    private static String formatDigitsWithPeriod(String digits) {
        if (digits == null || digits.isEmpty()) return "";
        try {
            long val = Long.parseLong(digits);
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
            symbols.setGroupingSeparator('.');
            DecimalFormat formatter = new DecimalFormat("#,##0", symbols);
            return formatter.format(val);
        } catch (NumberFormatException e) {
            return formatHugeDigits(digits, '.');
        }
    }

    private static String formatHugeDigits(String digits, char separator) {
        StringBuilder sb = new StringBuilder();
        int len = digits.length();
        for (int i = 0; i < len; i++) {
            if (i > 0 && (len - i) % 3 == 0) {
                sb.append(separator);
            }
            sb.append(digits.charAt(i));
        }
        return sb.toString();
    }
}

