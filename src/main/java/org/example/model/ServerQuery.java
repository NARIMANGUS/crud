package org.example.model;

import java.util.Objects;

/** Критерии поиска, фильтрации и сортировки. */
public record ServerQuery(String name, String country, Server.ServerStatus status,
                          Sort sort, boolean descending) {
    public ServerQuery {
        name = name == null ? "" : name.strip();
        country = country == null ? "" : country.strip();
        Objects.requireNonNull(sort, "Сортировка обязательна");
    }

    public enum Sort {
        NAME("name", "Название"), COUNTRY("country", "Страна"),
        CPU("cpu_cores", "CPU"), RAM("ram_mb", "RAM"),
        DISK("disk_gb", "Диск"), COST("monthly_cost", "Стоимость"),
        STATUS("status", "Статус"), CREATED("created_at", "Создание"),
        UPDATED("updated_at", "Обновление");

        private final String column;
        private final String label;
        Sort(String column, String label) { this.column = column; this.label = label; }
        public String column() { return column; }
        @Override public String toString() { return label; }
    }
}
