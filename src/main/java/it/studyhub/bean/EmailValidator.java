package it.studyhub.bean;

/**
 * Validatore sintattico lineare per indirizzi email nei Bean di input BCE,
 * privo di backtracking o ricorsioni regex.
 */
final class EmailValidator {

    private EmailValidator() {
        // Classe utility
    }

    static boolean isValid(String email) {
        if (email == null) {
            return false;
        }
        String trimmed = email.trim();
        if (trimmed.isEmpty() || containsWhitespace(trimmed)) {
            return false;
        }
        int atIndex = trimmed.indexOf('@');
        if (atIndex <= 0 || atIndex != trimmed.lastIndexOf('@') || atIndex == trimmed.length() - 1) {
            return false;
        }
        String domain = trimmed.substring(atIndex + 1);
        int dotIndex = domain.indexOf('.');
        return dotIndex > 0 && !domain.endsWith(".") && !domain.contains("..");
    }

    private static boolean containsWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
