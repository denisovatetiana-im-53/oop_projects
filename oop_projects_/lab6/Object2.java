package lab6;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class Object2 extends JFrame {

    private double[] data;

    private final String[] columnNames = {
            "Індекс",
            "Значення"
    };

    private final DefaultTableModelWithData tableModel =
            new DefaultTableModelWithData(columnNames);

    private final JLabel lblStatus = new JLabel(
            "Очікування даних від Lab6...",
            JLabel.CENTER
    );

    public Object2() {
        setTitle("Object2 - Генератор даних (double)");
        setSize(350, 420);
        setLocation(500, 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTable table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
    }

    private void generateData(int n, double min, double max) {

        data = new double[n];

        Random rand = new Random();

        for (int i = 0; i < n; i++) {
            data[i] = min + (max - min) * rand.nextDouble();
        }

        SwingUtilities.invokeLater(() -> {

            tableModel.setRowCount(0);

            for (int i = 0; i < data.length; i++) {
                tableModel.addRow(new Object[]{
                        i,
                        data[i]
                });
            }

            lblStatus.setText(
                    "Дані згенеровано та передано Lab6."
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

            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(
                            System.out,
                            StandardCharsets.UTF_8
                    ),
                    true
            );

            String line;

            while ((line = reader.readLine()) != null) {

                int n = Integer.parseInt(line.trim());

                double min = Double.parseDouble(
                        reader.readLine()
                );

                double max = Double.parseDouble(
                        reader.readLine()
                );

                if (n <= 0 || !Double.isFinite(min)
                        || !Double.isFinite(max) || min >= max) {
                    throw new IllegalArgumentException(
                            "Некоректні параметри!"
                    );
                }

                generateData(n, min, max);

                writer.println("DATA");

                for (double value : data) {
                    writer.println(value);
                }

                writer.println("END");
                writer.flush();
            }

        } catch (Exception e) {
            System.err.println(
                    "Помилка Object2: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        Object2[] window = new Object2[1];

        try {
            SwingUtilities.invokeAndWait(() -> {
                window[0] = new Object2();
                window[0].setVisible(true);
            });

            window[0].processCommands();

        } catch (Exception e) {
            System.err.println(
                    "Помилка запуску Object2: " + e.getMessage()
            );
        }
    }

    private static class DefaultTableModelWithData
            extends javax.swing.table.DefaultTableModel {

        public DefaultTableModelWithData(String[] columns) {
            super(columns, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}