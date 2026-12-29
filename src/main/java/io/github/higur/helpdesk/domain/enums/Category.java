package io.github.higur.helpdesk.domain.enums;

public enum Category {
    ACCESS(0, "ACCESS"), HARDWARE(1, "HARDWARE"), SOFTWARE(2, "SOFTWARE"),
    NETWORK(3, "NETWORK"), OTHER(4, "OTHER");

    private Integer code;
    private String description;

    Category(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static Category toEnum(Integer code) {
        if (code == null) {
            return null;
        }
        for (Category x : Category.values()) {
            if (code.equals(x.getCode())) {
                return x;
            }
        }
        throw new IllegalArgumentException("Invalid category");
    }
}
