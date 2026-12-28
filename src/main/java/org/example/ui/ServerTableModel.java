package org.example.ui;

import org.example.model.Server;
import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

final class ServerTableModel extends AbstractTableModel {
    private static final String[] HEADERS = {"Название", "IPv4", "IPv6", "Страна", "Провайдер",
            "CPU", "RAM, МБ", "Диск, ГБ", "Стоимость/мес.", "Статус", "Описание", "Создан", "Обновлён", "UUID"};
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());
    private List<Server> rows = List.of();
    void setRows(List<Server> servers) { rows = List.copyOf(servers); fireTableDataChanged(); }
    Server row(int index) { return rows.get(index); }
    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return HEADERS.length; }
    @Override public String getColumnName(int column) { return HEADERS[column]; }
    @Override public Object getValueAt(int rowIndex, int column) {
        Server s = rows.get(rowIndex);
        return switch (column) {
            case 0 -> s.getName(); case 1 -> s.getIpv4Address(); case 2 -> s.getIpv6Address();
            case 3 -> s.getCountry(); case 4 -> s.getProvider(); case 5 -> s.getCpuCores();
            case 6 -> s.getRamMb(); case 7 -> s.getDiskGb(); case 8 -> s.getMonthlyCost();
            case 9 -> s.getStatus(); case 10 -> s.getDescription();
            case 11 -> DATE.format(s.getCreatedAt()); case 12 -> DATE.format(s.getUpdatedAt());
            case 13 -> s.getId(); default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
