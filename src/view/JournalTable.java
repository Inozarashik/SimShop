package view;

import java.util.List;
import java.util.function.ToIntFunction;
import javax.swing.table.AbstractTableModel;
import domain.SimSale;
import input.Validators;

@SuppressWarnings("serial")
final class JournalTable extends AbstractTableModel {
    private static final String[] HEADERS = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"};
    private final ToIntFunction<SimSale> id;
    private List<SimSale> sales = List.of();

    JournalTable(ToIntFunction<SimSale> id) {
        this.id = id;
    }

    void display(List<SimSale> sales) {
        this.sales = List.copyOf(sales);
        fireTableDataChanged();
    }

    @Override public int getColumnCount() { return HEADERS.length; }
    @Override public int getRowCount() { return sales.size(); }
    @Override public String getColumnName(int column) { return HEADERS[column]; }
    @Override public boolean isCellEditable(int row, int column) { return false; }

    @Override
    public Object getValueAt(int row, int column) {
        SimSale s = sales.get(row);
        return switch (column) {
            case 0 -> id.applyAsInt(s);
            case 1 -> Validators.DATE_FORMAT.format(s.date());
            case 2 -> s.fullName();
            case 3 -> s.phone();
            case 4 -> s.tariff();
            case 5 -> s.price();
            case 6 -> s.passportSeries() + " " + s.passportNumber();
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
