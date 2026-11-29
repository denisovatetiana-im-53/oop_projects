package lab6;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Object2 extends JFrame {

    private double[] data;

    public Object2(int n, double min, double max) {
        setTitle("Object2 - Генератор даних (double)");
        setSize(350, 420);
        setLocation(500, 100);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        generateData(n, min, max);

        String[] columnNames = {"Індекс", "Значення"};
        Object[][] rowData = new Object[n][2];

        for (int i = 0; i < n; i++) {
            rowData[i][0] = i;
            rowData[i][1] = data[i];
        }

        JTable table = new JTable(rowData, columnNames);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel lblStatus = new JLabel(
                "Дані згенеровано та передано Lab6.",
                JLabel.CENTER
        );

        add(lblStatus, BorderLayout.SOUTH);
    }

    private void generateData(int n, double min, double max) {
        data = new double[n];

        Random rand = new Random();

        for (int i = 0; i < n; i++) {
            data[i] = min + (max - min) * rand.nextDouble();

            System.out.println(data[i]);
        }

        System.out.flush();
    }

    public static void main(String[] args) {
        try {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(System.in)
            );

            int n = Integer.parseInt(reader.readLine());
            double min = Double.parseDouble(reader.readLine());
            double max = Double.parseDouble(reader.readLine());

            if (n <= 0 || !Double.isFinite(min)
                    || !Double.isFinite(max) || min >= max) {
                throw new IllegalArgumentException(
                        "Некоректні параметри!"
                );
            }

            SwingUtilities.invokeLater(() ->
                    new Object2(n, min, max).setVisible(true)
            );

        } catch (Exception e) {
            System.err.println(
                    "Помилка Object2: " + e.getMessage()
            );
        }
    }
}