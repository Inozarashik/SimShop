package view;

import java.awt.*;
import java.util.List;
import java.util.function.ToIntFunction;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import domain.SimSale;
import application.SimShopModel;
import input.Validators;

import static javax.swing.BorderFactory.*;

@SuppressWarnings("serial")
public final class SimShopWindow extends JFrame implements SimShopView {
    private static final Color PAPER = Color.WHITE;
    private static final Color LINE = new Color(211, 211, 211);
    private static final Color BACK = new Color(245, 245, 245);
    private static final Font BODY = new Font(Font.DIALOG, Font.PLAIN, 14);
    private static final Font TITLE = BODY.deriveFont(Font.BOLD, 16f);

    private final JTextField name = input("name");
    private final JTextField series = input("series");
    private final JTextField number = input("number");
    private final JTextField code = input("code");
    private final JTextField phone = input("phone");
    private final JTextField date = input("date");
    private final JTextField query = input("query");
    private final JComboBox<String> tariff;
    private final JComboBox<String> filter;
    private final JComboBox<String> selected;
    private final JComboBox<String> period = combo("period", List.of("День", "Неделя", "Месяц", "Год"));
    private final JButton submit = new JButton("Оформить");
    private final JLabel message = label("message", "");
    private final JLabel shown = label("shown", "");
    private final JLabel unique = label("unique", "");
    private final JLabel totals = label("totals", "");
    private final JLabel count = label("count", "");
    private final JLabel sum = label("sum", "");
    private final JList<String> ranking = new JList<>();
    private final JournalTable journal;

    public SimShopWindow(List<String> tariffs, ToIntFunction<SimSale> id) {
        super("Салон связи — оформление SIM-карт");
        journal = new JournalTable(id);
        tariff = combo("tariff", tariffs);
        filter = combo("filter", tariffs);
        filter.insertItemAt("Все", 0);
        filter.setSelectedIndex(0);
        selected = combo("selected", tariffs);
        selected.setSelectedItem("Безлим");
        period.setSelectedItem("Год");
        date.setText(Validators.DATE_FORMAT.format(SimShopModel.TODAY));

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBorder(createEmptyBorder(10, 14, 10, 14));
        root.setBackground(BACK);
        JPanel north = panel(new BorderLayout(0, 8));
        north.setBackground(BACK);
        north.add(form(), BorderLayout.NORTH);
        north.add(filters(), BorderLayout.CENTER);
        root.add(north, BorderLayout.NORTH);
        root.add(table(), BorderLayout.CENTER);
        root.add(statistics(), BorderLayout.SOUTH);
        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getRootPane().setDefaultButton(submit);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(980, screen.width), Math.min(650, screen.height)));
        setSize(Math.min(1260, screen.width), Math.min(900, screen.height));
        setLocationRelativeTo(null);
    }

    private static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(PAPER);
        return p;
    }

    private static JPanel section(String title) {
        JPanel p = panel(new BorderLayout(10, 6));
        p.setBorder(createCompoundBorder(createLineBorder(LINE), createEmptyBorder(6, 14, 7, 14)));
        if (title != null) {
            JLabel caption = label(null, title);
            caption.setFont(TITLE);
            p.add(caption, BorderLayout.NORTH);
        }
        return p;
    }

    private static JLabel label(String id, String text) {
        JLabel label = new JLabel(text);
        label.setName(id);
        label.setFont(BODY);
        label.setForeground(Color.BLACK);
        return label;
    }

    private static JTextField input(String id) {
        JTextField field = new JTextField();
        field.setName(id);
        field.setFont(BODY);
        field.setForeground(Color.BLACK);
        field.setSelectionColor(LINE);
        field.setSelectedTextColor(Color.BLACK);
        field.setBorder(createCompoundBorder(createLineBorder(Color.LIGHT_GRAY),
                                              createEmptyBorder(4, 8, 4, 8)));
        field.setPreferredSize(new Dimension(95, 31));
        return field;
    }

    private static JComboBox<String> combo(String id, List<String> options) {
        JComboBox<String> list = new JComboBox<>(options.toArray(String[]::new));
        list.setName(id);
        list.setFont(BODY);
        list.setBackground(PAPER);
        list.setForeground(Color.BLACK);
        list.setPreferredSize(new Dimension(135, 31));
        return list;
    }

    private static JPanel field(String title, JComponent editor) {
        JPanel group = panel(new BorderLayout(0, 4));
        JLabel caption = label(null, title);
        caption.setFont(BODY.deriveFont(13f));
        caption.setLabelFor(editor);
        group.add(caption, BorderLayout.NORTH);
        group.add(editor, BorderLayout.CENTER);
        return group;
    }

    private JPanel form() {
        JPanel p = section(null);
        JPanel header = panel(new BorderLayout());
        JLabel title = label(null, "Новое оформление");
        title.setFont(TITLE);
        header.add(title, BorderLayout.WEST);
        header.add(message, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        JPanel grid = panel(new GridLayout(2, 4, 16, 6));
        grid.add(field("ФИО клиента", name));
        grid.add(field("Серия паспорта", series));
        grid.add(field("Номер паспорта", number));
        grid.add(field("Код подразделения", code));
        grid.add(field("Номер телефона", phone));
        grid.add(field("Дата оформления", date));
        grid.add(field("Тариф", tariff));
        submit.setName("add");
        submit.setFont(BODY.deriveFont(Font.BOLD));
        submit.setBackground(new Color(38, 38, 38));
        submit.setForeground(PAPER);
        submit.setBorder(createEmptyBorder(4, 12, 4, 12));
        grid.add(field(" ", submit));
        p.add(grid);
        return p;
    }

    private JPanel filters() {
        JPanel p = section(null);
        JPanel controls = panel(new GridLayout(1, 3, 16, 0));
        controls.add(field("Тариф", filter));
        controls.add(field("ФИО содержит", query));
        shown.setHorizontalAlignment(SwingConstants.RIGHT);
        shown.setFont(BODY.deriveFont(Font.BOLD));
        controls.add(shown);
        p.add(controls);
        return p;
    }

    private JPanel table() {
        JTable t = new JTable(journal);
        t.setName("table");
        t.setFont(BODY);
        t.setRowHeight(25);
        t.setForeground(Color.BLACK);
        t.setSelectionBackground(new Color(226, 226, 226));
        t.setSelectionForeground(Color.BLACK);
        t.setShowVerticalLines(false);
        t.setGridColor(LINE);
        t.setFillsViewportHeight(true);
        int[] widths = {55, 142, 266, 175, 140, 103, 158};
        for (int i = 0; i < widths.length; i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(1, 30));
        t.getTableHeader().setDefaultRenderer((table, value, sel, focus, row, col) -> {
            JLabel title = label(null, value.toString());
            title.setOpaque(true);
            title.setBackground(new Color(234, 234, 234));
            title.setFont(BODY.deriveFont(Font.BOLD));
            title.setBorder(createEmptyBorder(0, 9, 0, 0));
            return title;
        });
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean sel, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(table, value, sel, focus, row, col);
                setBorder(createEmptyBorder(0, 9, 0, 4));
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(t);
        scroll.setBorder(createEmptyBorder());
        JPanel p = section("Журнал оформлений");
        p.add(scroll);
        return p;
    }

    private JPanel card(String title, JComboBox<String> list, JLabel value) {
        JPanel box = section(title);
        box.add(list, BorderLayout.CENTER);
        value.setFont(BODY.deriveFont(Font.BOLD, 26f));
        value.setHorizontalAlignment(SwingConstants.CENTER);
        box.add(value, BorderLayout.SOUTH);
        return box;
    }

    private JPanel statistics() {
        JPanel bottom = panel(new BorderLayout(0, 8));
        bottom.setBackground(BACK);
        JPanel cards = panel(new GridLayout(1, 3, 10, 0));
        cards.setBackground(BACK);
        cards.add(card("Оформлено за период", period, count));
        cards.add(card("Выручка по тарифу", selected, sum));
        JPanel top = section("Топ-3 тарифа");
        ranking.setName("ranking");
        ranking.setFont(BODY);
        ranking.setForeground(Color.BLACK);
        ranking.setSelectionBackground(PAPER);
        ranking.setSelectionForeground(Color.BLACK);
        ranking.setFocusable(false);
        ranking.setFixedCellHeight(23);
        top.add(ranking);
        cards.add(top);
        bottom.add(cards);
        JPanel status = panel(new BorderLayout());
        status.setBackground(BACK);
        status.setBorder(createEmptyBorder(2, 8, 2, 8));
        totals.setFont(BODY.deriveFont(Font.BOLD));
        status.add(totals, BorderLayout.WEST);
        status.add(unique, BorderLayout.EAST);
        bottom.add(status, BorderLayout.SOUTH);
        return bottom;
    }

    public void connect(SimShopListener actions) {
        submit.addActionListener(e -> actions.onAdd());
        filter.addActionListener(e -> actions.onFilterChanged());
        period.addActionListener(e -> actions.onPeriodChanged());
        selected.addActionListener(e -> actions.onStatTariffChanged());
        query.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actions.onFilterChanged(); }
            public void removeUpdate(DocumentEvent e) { actions.onFilterChanged(); }
            public void changedUpdate(DocumentEvent e) { actions.onFilterChanged(); }
        });
    }

    @Override public String[] formValues() {
        return new String[] { name.getText(), series.getText(), number.getText(),
                              code.getText(), phone.getText(), date.getText() };
    }
    @Override public String formTariff() { return (String) tariff.getSelectedItem(); }
    @Override public String filterName() { return query.getText(); }
    @Override public String filterTariff() { return (String) filter.getSelectedItem(); }
    @Override public String statPeriod() { return (String) period.getSelectedItem(); }
    @Override public String statTariff() { return (String) selected.getSelectedItem(); }
    @Override public void showTable(List<SimSale> list) { journal.display(list); }
    @Override public void showPeriodCount(int n) { count.setText(Integer.toString(n)); }
    @Override public void showTariffRevenue(int n) { sum.setText(n + " ₽"); }
    @Override public void showTop3(List<String> lines) { ranking.setListData(lines.toArray(String[]::new)); }
    @Override public void showUnique(int n) { unique.setText("Уникальных клиентов: " + n); }

    @Override public void showStatus(int n, int total, int revenue, String average) {
        shown.setText("Показано " + n + " из " + total);
        String check = "—".equals(average) ? average : average + " ₽";
        totals.setText("Записей: " + n + "       Выручка: " + revenue + " ₽       Средний чек: " + check);
    }

    @Override public void showError(String error) {
        message.setForeground(new Color(188, 21, 21));
        message.setText(error);
    }

    @Override public void clearError() {
        message.setForeground(Color.BLACK);
        message.setText("Номер оформлен");
    }
}
