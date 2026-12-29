package io.github.higur.helpdesk.domain;

import java.util.Locale;

public final class IdentityNormalizer {

    private IdentityNormalizer() {
    }

    public static String email(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public static String cpf(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }
}
