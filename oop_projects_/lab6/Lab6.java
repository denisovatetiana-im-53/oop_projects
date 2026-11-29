package lab6;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Lab6 extends JFrame {

    private JTextField tfN = new JTextField("10", 10);
    private JTextField tfMin = new JTextField("-50.0", 10);
    private JTextField tfMax = new JTextField("50.0", 10);

    private JButton btnStart;

    private volatile Process process2;
    private volatile Process process3;

    private volatile boolean running = false;
    private volatile boolean closing = false;

    public Lab6() {
        setTitle("Lab6 - Головний Менеджер (Варіант 2)");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocation(100, 100);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel(" Кількість елементів (n):"));
        add(tfN);

        add(new JLabel(" Мінімальне значення (Min):"));
        add(tfMin);

        add(new JLabel(" Максимальне значення (Max):"));
        add(tfMax);

        btnStart = new JButton("Запустити систему");
        add(btnStart);

        btnStart.addActionListener(e -> startSystem());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closing = true;
                closeProcesses();
                dispose();
                System.exit(0);
            }
        });
    }

    private void startSystem() {
        if (running || closing) {
            return;
        }

        int n;
        double min;
        double max;

        try {
            n = Integer.parseInt(tfN.getText().trim());
            min = Double.parseDouble(tfMin.getText().trim());
            max = Double.parseDouble(tfMax.getText().trim());

            if (n <= 0 || !Double.isFinite(min)
                    || !Double.isFinite(max) || min >= max) {
                JOptionPane.showMessageDialog(
                        this,
                        "Перевірте введені значення!",
                        "Помилка",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Введіть коректні числові значення!",
                    "Помилка",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        running = true;
        btnStart.setEnabled(false);

        Thread worker = new Thread(() -> {
            try {
                String classpath = System.getProperty("java.class.path");

                String javaPath = System.getProperty("java.home")
                        + File.separator + "bin"
                        + File.separator
                        + (System.getProperty("os.name").toLowerCase()
                        .contains("win") ? "java.exe" : "java");

                process2 = new ProcessBuilder(
                        javaPath,
                        "-cp",
                        classpath,
                        "lab6.Object2"
                ).redirectError(ProcessBuilder.Redirect.INHERIT)
                 .start();

                if (closing) {
                    closeProcesses();
                    return;
                }

                PrintWriter writer2 = new PrintWriter(
                        new OutputStreamWriter(process2.getOutputStream())
                );

                writer2.println(n);
                writer2.println(min);
                writer2.println(max);
                writer2.close();

                BufferedReader reader2 = new BufferedReader(
                        new InputStreamReader(process2.getInputStream())
                );

                List<String> data = new ArrayList<>();

                for (int i = 0; i < n; i++) {
                    String line = reader2.readLine();

                    if (line == null) {
                        throw new IOException(
                                "Object2 не передав усі числа!"
                        );
                    }

                    data.add(line);
                }

                if (closing) {
                    return;
                }

                process3 = new ProcessBuilder(
                        javaPath,
                        "-cp",
                        classpath,
                        "lab6.Object3"
                ).redirectError(ProcessBuilder.Redirect.INHERIT)
                 .start();

                if (closing) {
                    closeProcesses();
                    return;
                }

                PrintWriter writer3 = new PrintWriter(
                        new OutputStreamWriter(process3.getOutputStream())
                );

                for (String value : data) {
                    writer3.println(value);
                }

                writer3.close();

                SwingUtilities.invokeLater(() -> {
                    if (!closing) {
                        JOptionPane.showMessageDialog(
                                this,
                                "Дані успішно передано Object3!",
                                "Результат",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                });

            } catch (Exception ex) {
                if (!closing) {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(
                                    this,
                                    "Помилка: " + ex.getMessage(),
                                    "Помилка",
                                    JOptionPane.ERROR_MESSAGE
                            )
                    );
                }

                closeProcesses();

            } finally {
                running = false;

                SwingUtilities.invokeLater(() -> {
                    if (!closing) {
                        btnStart.setEnabled(true);
                    }
                });
            }
        });

        worker.start();
    }

    private void closeProcesses() {
        Process p2 = process2;
        Process p3 = process3;

        if (p2 != null && p2.isAlive()) {
            p2.destroyForcibly();
        }

        if (p3 != null && p3.isAlive()) {
            p3.destroyForcibly();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new Lab6().setVisible(true)
        );
    }
}