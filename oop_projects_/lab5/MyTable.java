package lab5;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MyTable extends JFrame {

    private final DefaultTableModel model;
    private final JTable table;

    private TableEventListener listener;

    private boolean updating = false;

    public MyTable() {
        setTitle("Таблиця фігур");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {
                "№",
                "Назва фігури",
                "Координати"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.getSelectionModel().addListSelectionListener(
                this::selectionChanged
        );

        JButton deleteButton = new JButton("Видалити");

        deleteButton.addActionListener(
                e -> deleteSelectedShape()
        );

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(deleteButton);

        setLayout(new BorderLayout());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setTableEventListener(TableEventListener listener) {
        this.listener = listener;
    }

    public void setShapes(Shape[] shapes, int count) {
        updating = true;

        model.setRowCount(0);

        for (int i = 0; i < count; i++) {
            Shape shape = shapes[i];

            if (shape != null) {
                String coordinates =
                        "(" + shape.x1 + ", " + shape.y1 + ") - (" +
                        shape.x2 + ", " + shape.y2 + ")";

                model.addRow(new Object[]{
                        i + 1,
                        shape.getName(),
                        coordinates
                });
            }
        }

        updating = false;
    }

    private void selectionChanged(ListSelectionEvent e) {
        if (e.getValueIsAdjusting() || updating) {
            return;
        }

        int selectedRow = table.getSelectedRow();

        if (selectedRow >= 0 && listener != null) {
            listener.onShapeSelected(selectedRow);
        }
    }

    private void deleteSelectedShape() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Спочатку виберіть фігуру!",
                    "Повідомлення",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        if (listener != null) {
            listener.onShapeDeleted(selectedRow);
        }
    }
}
