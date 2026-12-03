package lab6;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Lab6 extends JFrame {

    private final JTextField tfN = new JTextField("10", 10);
    private final JTextField tfMin = new JTextField("-50.0", 10);
    private final JTextField tfMax = new JTextField("50.0", 10);

    private final JButton btnStart;

    private Process process2;
    private Process process3;

    private BufferedReader reader2;
    private PrintWriter writer2;

    private PrintWriter writer3;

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
                ensureProcesses();

                if (closing) {
                    return;
                }

                writer2.println(n);
                writer2.println(min);
                writer2.println(max);
                writer2.flush();

                List<String> data = new ArrayList<>();

                String response = reader2.readLine();

                if (!"DATA".equals(response)) {
                    throw new IOException(
                            "Object2 не відповідає!"
                    );
                }

                for (int i = 0; i < n; i++) {

                    String line = reader2.readLine();

                    if (line == null) {
                        throw new IOException(
                                "Object2 не передав усі числа!"
                        );
                    }

                    data.add(line);
                }

                String end = reader2.readLine();

                if (!"END".equals(end)) {
                    throw new IOException(
                            "Помилка завершення передачі даних!"
                    );
                }

                if (closing) {
                    return;
                }

                writer3.println(n);

                for (String value : data) {
                    writer3.println(value);
                }

                writer3.flush();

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

    private void ensureProcesses() throws IOException {

        String classpath = System.getProperty("java.class.path");

        String javaPath = System.getProperty("java.home")
                + File.separator + "bin"
                + File.separator
                + (System.getProperty("os.name").toLowerCase()
                .contains("win") ? "java.exe" : "java");

        if (process2 == null || !process2.isAlive()) {

            closeObject2();

            process2 = new ProcessBuilder(
                    javaPath,
                    "-cp",
                    classpath,
                    "lab6.Object2"
            )
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

            reader2 = new BufferedReader(
                    new InputStreamReader(
                            process2.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            writer2 = new PrintWriter(
                    new OutputStreamWriter(
                            process2.getOutputStream(),
                            StandardCharsets.UTF_8
                    ),
                    true
            );
        }

        if (process3 == null || !process3.isAlive()) {

            closeObject3();

            process3 = new ProcessBuilder(
                    javaPath,
                    "-cp",
                    classpath,
                    "lab6.Object3"
            )
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();

            writer3 = new PrintWriter(
                    new OutputStreamWriter(
                            process3.getOutputStream(),
                            StandardCharsets.UTF_8
                    ),
                    true
            );
        }
    }

    private void closeObject2() {

        if (writer2 != null) {
            writer2.close();
            writer2 = null;
        }

        if (reader2 != null) {
            try {
                reader2.close();
            } catch (IOException ignored) {
            }

            reader2 = null;
        }

        if (process2 != null) {
            process2.destroyForcibly();
            process2 = null;
        }
    }

    private void closeObject3() {

        if (writer3 != null) {
            writer3.close();
            writer3 = null;
        }

        if (process3 != null) {
            process3.destroyForcibly();
            process3 = null;
        }
    }

    private void closeProcesses() {

        closeObject2();
        closeObject3();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
                new Lab6().setVisible(true)
        );
    }
}