package io.github.wasmartsplitter;

final class PhoneNumber {
    private PhoneNumber() {}

    static String internationalDigits(String input) {
        String trimmed = input.trim();
        if (!trimmed.startsWith("+")) return null;
        StringBuilder digits = new StringBuilder();
        for (int i = 1; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch >= '0' && ch <= '9') {
                digits.append(ch);
            } else if (!Character.isWhitespace(ch) && !Character.isSpaceChar(ch)
                    && ch != '-' && ch != '(' && ch != ')' && ch != '.') {
                return null;
            }
        }
        return digits.length() >= 7 && digits.length() <= 15 && digits.charAt(0) != '0'
                ? digits.toString() : null;
    }
}
