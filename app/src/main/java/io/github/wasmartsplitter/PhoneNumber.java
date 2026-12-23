package io.github.wasmartsplitter;

final class PhoneNumber {
    private PhoneNumber() {}

    static String internationalDigits(String input) {
        String trimmed = input.trim();
        boolean international = trimmed.startsWith("+");
        StringBuilder digits = new StringBuilder();
        for (int i = international ? 1 : 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (ch >= '0' && ch <= '9') {
                digits.append(ch);
            } else if (!Character.isWhitespace(ch) && !Character.isSpaceChar(ch)
                    && ch != '-' && ch != '(' && ch != ')' && ch != '.') {
                return null;
            }
        }
        String number = digits.toString();
        if (!international) {
            if (number.startsWith("08")) number = "62" + number.substring(1);
            else if (!number.startsWith("628")) return null;
        }
        int minLength = number.startsWith("628") ? 10 : 7;
        return number.length() >= minLength && number.length() <= 15 && number.charAt(0) != '0'
                ? number : null;
    }
}
