package org.example.ui;

import org.example.model.Server;
import org.example.model.ServerQuery;
import org.example.service.ServerService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public final class ServerView extends JFrame {
    private static final Color BG = new Color(241, 245, 249);
    private static final Color INK = new Color(24, 39, 58);
    private static final Color ACCENT = new Color(32, 99, 174);
    final JTextField name = new JTextField(15), country = new JTextField(10);
    final JComboBox<String> status = new JComboBox<>(new String[]{"Все", "ONLINE", "OFFLINE", "UNKNOWN"});
    final JComboBox<ServerQuery.Sort> sort = new JComboBox<>(ServerQuery.Sort.values());
    final JCheckBox descending = new JCheckBox("По убыванию");
    final JComboBox<Integer> size = new JComboBox<>(new Integer[]{10, 25, 50, 100});
    final JButton search = new JButton("Найти"), reset = new JButton("Сбросить");
    final JButton create = new JButton("+ Добавить"), edit = new JButton("Редактировать"), delete = new JButton("Удалить");
    final JButton refresh = new JButton("Обновить"), previous = new JButton("← Назад"), next = new JButton("Вперёд →");
    final JLabel summary = new JLabel("Загрузка…"), page = new JLabel("Страница 1 из 1");
    final ServerTableModel model = new ServerTableModel();
    final JTable table = new JTable(model);
    private boolean busy;
    private boolean hasPrevious, hasNext;

    public ServerView() {
        super("Infrastructure Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 560));
        setSize(1360, 800);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 24, 18, 24));
        setContentPane(root);
        JPanel top = new JPanel(); top.setOpaque(false); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        JPanel heading = new JPanel(new BorderLayout()); heading.setOpaque(false);
        JLabel title = new JLabel("Infrastructure Manager");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f)); title.setForeground(INK);
        JLabel subtitle = new JLabel("Управление серверной инфраструктурой");
        subtitle.setForeground(new Color(91, 109, 129));
        JPanel titles = new JPanel(); titles.setOpaque(false); titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title); titles.add(Box.createVerticalStrut(5)); titles.add(subtitle);
        heading.add(titles, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8)); actions.setOpaque(false);
        create.setBackground(ACCENT); create.setForeground(Color.WHITE);
        actions.add(create); actions.add(edit); actions.add(delete); actions.add(refresh);
        heading.add(actions, BorderLayout.EAST); top.add(heading); top.add(Box.createVerticalStrut(18));
        JPanel filters = new JPanel(new GridBagLayout()); filters.setBackground(Color.WHITE);
        filters.setBorder(new EmptyBorder(12, 14, 12, 14));
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(3, 5, 3, 5); c.anchor = GridBagConstraints.WEST;
        addFilter(filters, c, 0, "Название", name); addFilter(filters, c, 1, "Страна", country);
        addFilter(filters, c, 2, "Статус", status); addFilter(filters, c, 3, "Сортировка", sort);
        c.gridx=4; c.gridy=1; filters.add(descending,c); c.gridx=5; filters.add(search,c); c.gridx=6; filters.add(reset,c);
        c.gridx=7; c.weightx=1; filters.add(Box.createHorizontalGlue(),c);
        top.add(filters); root.add(top, BorderLayout.NORTH);

        table.setRowHeight(36); table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setShowVerticalLines(false); table.setGridColor(new Color(226,232,240));
        table.setSelectionBackground(new Color(213,230,250)); table.setSelectionForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        int[] widths={145,125,155,85,130,55,85,85,125,100,210,150,150,290};
        for(int i=0;i<widths.length;i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t,Object value,boolean selected,boolean focus,int row,int column) {
                JLabel label=(JLabel)super.getTableCellRendererComponent(t,value,selected,focus,row,column);
                label.setBorder(new EmptyBorder(0,8,0,8)); label.setToolTipText(value==null?null:value.toString());
                setBackground(selected?t.getSelectionBackground():row%2==0?Color.WHITE:new Color(248,250,252));
                setForeground(selected?INK:column==9 && value==Server.ServerStatus.ONLINE?new Color(20,115,74):
                        column==9 && value==Server.ServerStatus.OFFLINE?new Color(170,55,48):INK);
                return label;
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(213,223,235)));
        root.add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false);
        bottom.add(summary,BorderLayout.WEST);
        JPanel paging = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0)); paging.setOpaque(false);
        paging.add(new JLabel("На странице:")); paging.add(size); paging.add(previous); paging.add(page); paging.add(next);
        bottom.add(paging,BorderLayout.EAST); root.add(bottom,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> updateEnabled());
        updateEnabled();
    }

    private void addFilter(JPanel panel, GridBagConstraints c, int column, String label, JComponent input) {
        c.gridx=column; c.gridy=0; panel.add(new JLabel(label),c);
        c.gridy=1; panel.add(input,c);
    }

    ServerQuery query() {
        return new ServerQuery(name.getText(), country.getText(), status.getSelectedIndex()==0?null:
                Server.ServerStatus.valueOf((String)status.getSelectedItem()),
                (ServerQuery.Sort)sort.getSelectedItem(),descending.isSelected());
    }
    int pageSize() { return (Integer)size.getSelectedItem(); }
    Server selected() {
        int row=table.getSelectedRow();
        if (row < 0 || row >= table.getRowCount()) return null;
        int modelRow = table.convertRowIndexToModel(row);
        return modelRow < model.getRowCount() ? model.row(modelRow) : null;
    }
    void showPage(ServerService.Page data) {
        model.setRows(data.servers());
        hasPrevious=data.number()>1; hasNext=data.number()<data.totalPages();
        summary.setText("Найдено серверов: "+data.totalRecords()+(data.totalRecords()==0?" · Нет записей":""));
        page.setText("Страница "+data.number()+" из "+data.totalPages());
        updateEnabled();
    }
    void setBusy(boolean value) {
        busy=value; setCursor(Cursor.getPredefinedCursor(value?Cursor.WAIT_CURSOR:Cursor.DEFAULT_CURSOR));
        updateEnabled();
    }
    private void updateEnabled() {
        for(JComponent control:new JComponent[]{name,country,status,sort,descending,size,search,reset,create,refresh,table})
            control.setEnabled(!busy);
        edit.setEnabled(!busy&&selected()!=null); delete.setEnabled(!busy&&selected()!=null);
        previous.setEnabled(!busy&&hasPrevious); next.setEnabled(!busy&&hasNext);
    }
    void error(String text) { JOptionPane.showMessageDialog(this,text,"Ошибка",JOptionPane.ERROR_MESSAGE); }
}
