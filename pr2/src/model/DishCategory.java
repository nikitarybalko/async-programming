package model;

/**
 * Категорія страви. Порядок констант = порядок подачі (спершу салати, потім гаряче, потім напої).
 * Кожна категорія готується у власному цеху кухні.
 */
public enum DishCategory {
    SALAD("Холодний цех"),
    HOT("Гарячий цех"),
    DRINK("Бар");

    private final String station;

    DishCategory(String station) {
        this.station = station;
    }

    public String station() {
        return station;
    }
}
