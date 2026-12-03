package lab5;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    private final MyEditor editor;
    private final MyTable tableWindow;

    private JPanel drawPanel;

    private int startX, startY;
    private int currentX, currentY;

    private boolean isDrawing = false;

    public MainFrame() {
        editor = MyEditor.getInstance();
        tableWindow = new MyTable();

        setTitle("Лабораторна робота №5 - Варіант 10");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createDrawPanel();
        createMenu();
        createToolBar();

        editor.setTableWindow(tableWindow);

        tableWindow.setTableEventListener(new TableEventListener() {

            @Override
            public void onShapeSelected(int index) {
                editor.selectShape(index);
                drawPanel.repaint();
            }

            @Override
            public void onShapeDeleted(int index) {
                editor.deleteShape(index);
                drawPanel.repaint();
            }
        });

        tableWindow.setVisible(true);
    }

    private void createDrawPanel() {
        drawPanel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                Graphics2D g2d = (Graphics2D) g.create();

                editor.paint(g2d);

                if (isDrawing) {
                    Shape prototype = editor.getCurrentPrototype();

                    prototype.set(
                            startX,
                            startY,
                            currentX,
                            currentY
                    );

                    prototype.showRubber(g2d);
                }

                g2d.dispose();
            }
        };

        drawPanel.setBackground(Color.WHITE);

        drawPanel.addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                startX = e.getX();
                startY = e.getY();

                currentX = startX;
                currentY = startY;

                isDrawing = true;
                drawPanel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isDrawing) {
                    currentX = e.getX();
                    currentY = e.getY();

                    editor.addShape(
                            startX,
                            startY,
                            currentX,
                            currentY
                    );

                    isDrawing = false;

                    drawPanel.repaint();
                }
            }
        });

        drawPanel.addMouseMotionListener(new MouseMotionAdapter() {

            @Override
            public void mouseDragged(MouseEvent e) {
                currentX = e.getX();
                currentY = e.getY();

                drawPanel.repaint();
            }
        });

        add(drawPanel, BorderLayout.CENTER);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenu figureMenu = new JMenu("Фігури");
        JMenu windowMenu = new JMenu("Вікно");

        JMenuItem loadItem = new JMenuItem("Завантажити");
        JMenuItem saveItem = new JMenuItem("Зберегти");
        JMenuItem exitItem = new JMenuItem("Вихід");

        loadItem.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();

            fileChooser.setDialogTitle(
                    "Виберіть файл для завантаження"
            );

            fileChooser.setFileSelectionMode(
                    JFileChooser.FILES_ONLY
            );

            int result = fileChooser.showOpenDialog(this);

            if (result == JFileChooser.APPROVE_OPTION) {
                editor.loadFromFile(
                        fileChooser.getSelectedFile()
                );

                drawPanel.repaint();
            }
        });

        saveItem.addActionListener(e -> {
            editor.saveAllToFile();

            JOptionPane.showMessageDialog(
                    this,
                    "Фігури збережено!"
            );
        });

        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(loadItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        addFigureMenuItem(figureMenu, "Точка");
        addFigureMenuItem(figureMenu, "Лінія");
        addFigureMenuItem(figureMenu, "Прямокутник");
        addFigureMenuItem(figureMenu, "Еліпс");
        addFigureMenuItem(figureMenu, "Лінія з кружечками");
        addFigureMenuItem(figureMenu, "Куб");

        JMenuItem showTableItem =
                new JMenuItem("Показати таблицю");

        showTableItem.addActionListener(e -> {
            tableWindow.setVisible(true);
        });

        windowMenu.add(showTableItem);

        menuBar.add(fileMenu);
        menuBar.add(figureMenu);
        menuBar.add(windowMenu);

        setJMenuBar(menuBar);
    }

    private void addFigureMenuItem(JMenu menu, String name) {
        JMenuItem item = new JMenuItem(name);

        item.addActionListener(e -> {
            editor.setCurrentPrototype(name);
        });

        menu.add(item);
    }

    private void createToolBar() {
        JToolBar toolBar = new JToolBar();

        addToolButton(toolBar, "Точка", "•");
        addToolButton(toolBar, "Лінія", "—");
        addToolButton(toolBar, "Прямокутник", "□");
        addToolButton(toolBar, "Еліпс", "○");
        addToolButton(toolBar, "Лінія з кружечками", "●—●");
        addToolButton(toolBar, "Куб", "▱");

        add(toolBar, BorderLayout.NORTH);
    }

    private void addToolButton(
            JToolBar toolBar,
            String name,
            String iconText
    ) {
        JButton button = new JButton(iconText);

        button.setToolTipText(name);

        button.addActionListener(e -> {
            editor.setCurrentPrototype(name);
            drawPanel.requestFocusInWindow();
        });

        toolBar.add(button);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}