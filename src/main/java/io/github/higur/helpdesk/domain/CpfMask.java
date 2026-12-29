package io.github.higur.helpdesk.domain;

public final class CpfMask {

    private CpfMask() {
    }

    public static String mask(String cpf) {
        if (cpf == null) {
            return null;
        }
        String digits = cpf.replaceAll("\\D", "");
        if (digits.length() != 11) {
            return "***.***.***-**";
        }
        return "***.***.***-" + digits.substring(9);
    }
}
