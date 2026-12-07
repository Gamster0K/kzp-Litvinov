package ua.lpnu.kzp;

import java.util.Locale;

public enum PlantKind {
    CONIFER("\u0445\u0432\u043e\u0439\u043d\u0456"),
    DECIDUOUS("\u043b\u0438\u0441\u0442\u044f\u043d\u0456"),
    FRUIT("\u043f\u043b\u043e\u0434\u043e\u0432\u0456"),
    FLOWERING("\u043a\u0432\u0456\u0442\u0443\u0447\u0456");

    private final String label;

    PlantKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static PlantKind fromLabel(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("\u043f\u043e\u0440\u043e\u0436\u043d\u044f \u043a\u0430\u0442\u0435\u0433\u043e\u0440\u0456\u044f \u0440\u043e\u0441\u043b\u0438\u043d\u0438");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        for (PlantKind kind : values()) {
            if (kind.label.equals(normalized) || kind.name().toLowerCase(Locale.ROOT).equals(normalized)) {
                return kind;
            }
        }
        throw new IllegalArgumentException("\u043d\u0435\u0432\u0456\u0434\u043e\u043c\u0430 \u043a\u0430\u0442\u0435\u0433\u043e\u0440\u0456\u044f \u0440\u043e\u0441\u043b\u0438\u043d\u0438: " + raw.trim());
    }
}
