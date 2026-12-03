package lab6;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Object3 extends JFrame {

    private final List<Double> sortedData = new ArrayList<>();

    private final javax.swing.table.DefaultTableModel model;

    private final JLabel lblStatus = new JLabel(
            "Очікування даних від Lab6...",
            JLabel.CENTER
    );

    public Object3() {
        setTitle("Object3 - Сортування даних");
        setSize(350, 420);
        setLocation(880, 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        String[] columnNames = {
                "Індекс",
                "Відсортоване значення"
        };

        model = new javax.swing.table.DefaultTableModel(
                columnNames,
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private void readData(int n, BufferedReader reader)
            throws IOException {

        sortedData.clear();

        for (int i = 0; i < n; i++) {

            String line = reader.readLine();

            if (line == null) {
                throw new IOException(
                        "Не всі дані отримано від Lab6!"
                );
            }

            sortedData.add(
                    Double.parseDouble(line.trim())
            );
        }

        Collections.sort(sortedData);

        SwingUtilities.invokeLater(() -> {

            model.setRowCount(0);

            for (int i = 0; i < sortedData.size(); i++) {

                model.addRow(new Object[]{
                        i,
                        sortedData.get(i)
                });
            }

            lblStatus.setText(
                    "Дані отримано та відсортовано."
            );
        });
    }

    private void processCommands() {

        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            System.in,
                            StandardCharsets.UTF_8
                    )
            );

            String line;

            while ((line = reader.readLine()) != null) {

                int n = Integer.parseInt(line.trim());

                if (n <= 0) {
                    throw new IllegalArgumentException(
                            "Некоректна кількість елементів!"
                    );
                }

                readData(n, reader);
            }

        } catch (Exception e) {
            System.err.println(
                    "Помилка Object3: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        Object3[] window = new Object3[1];

        try {
            SwingUtilities.invokeAndWait(() -> {
                window[0] = new Object3();
                window[0].setVisible(true);
            });

            window[0].processCommands();

        } catch (Exception e) {
            System.err.println(
                    "Помилка запуску Object3: " + e.getMessage()
            );
        }
    }
}