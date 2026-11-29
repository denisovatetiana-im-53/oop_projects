package lab5;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class MyEditor {
    private static final int MAX_SHAPES = 110;

    private static MyEditor instance;

    private final Shape[] pshape = new Shape[MAX_SHAPES];

    private int shapeCount = 0;

    private Shape currentPrototype;

    private MyTable tableWindow;

    private static final String FILE_NAME = "shapes.txt";

    private MyEditor() {
        currentPrototype = new RectShape();
    }

    public static MyEditor getInstance() {
        if (instance == null) {
            instance = new MyEditor();
        }
        return instance;
    }

    public void setCurrentPrototype(String name) {
        switch (name) {
            case "Точка":
                currentPrototype = new PointShape();
                break;
            case "Лінія":
                currentPrototype = new LineShape();
                break;
            case "Прямокутник":
                currentPrototype = new RectShape();
                break;
            case "Еліпс":
                currentPrototype = new EllipseShape();
                break;
            case "Лінія з кружечками":
                currentPrototype = new LineOOShape();
                break;
            case "Куб":
                currentPrototype = new CubeShape();
                break;
            default:
                currentPrototype = new RectShape();
                break;
        }
    }

    public Shape getCurrentPrototype() {
        return currentPrototype;
    }

    public void addShape(int x1, int y1, int x2, int y2) {
        if (shapeCount >= MAX_SHAPES) {
            return;
        }

        Shape newShape;

        try {
            newShape = currentPrototype.getClass()
                    .getDeclaredConstructor()
                    .newInstance();
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        newShape.set(x1, y1, x2, y2);

        pshape[shapeCount] = newShape;
        shapeCount++;

        rewriteFile();
        updateTable();
    }

    public void paint(Graphics2D g2d) {
        for (int i = 0; i < shapeCount; i++) {
            if (pshape[i] != null) {
                pshape[i].show(g2d);
            }
        }
    }

    public void selectShape(int index) {
        if (index < 0 || index >= shapeCount) {
            return;
        }

        for (int i = 0; i < shapeCount; i++) {
            if (pshape[i] != null) {
                pshape[i].setSelected(i == index);
            }
        }
    }

    public void deleteShape(int index) {
        if (index < 0 || index >= shapeCount) {
            return;
        }

        for (int i = index; i < shapeCount - 1; i++) {
            pshape[i] = pshape[i + 1];
        }

        shapeCount--;
        pshape[shapeCount] = null;

        rewriteFile();
        updateTable();
    }

    public int getShapeCount() {
        return shapeCount;
    }

    public Shape[] getShapes() {
        return pshape;
    }

    public void setTableWindow(MyTable tableWindow) {
        this.tableWindow = tableWindow;
        updateTable();
    }

    private void updateTable() {
        if (tableWindow != null) {
            tableWindow.setShapes(pshape, shapeCount);
        }
    }

    public void saveAllToFile() {
        rewriteFile();
    }

    private void rewriteFile() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(FILE_NAME, false),
                        StandardCharsets.UTF_8
                ))) {

            for (int i = 0; i < shapeCount; i++) {
                Shape shape = pshape[i];

                if (shape != null) {
                    writer.write(
                            shape.getName() + " " +
                            shape.x1 + " " +
                            shape.y1 + " " +
                            shape.x2 + " " +
                            shape.y2
                    );

                    writer.newLine();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromFile() {
        shapeCount = 0;

        for (int i = 0; i < MAX_SHAPES; i++) {
            pshape[i] = null;
        }

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            updateTable();
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(file),
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null
                    && shapeCount < MAX_SHAPES) {

                String[] parts = line.trim().split("\\s+");

                if (parts.length < 5) {
                    continue;
                }

                try {
                    int x1 = Integer.parseInt(parts[parts.length - 4]);
                    int y1 = Integer.parseInt(parts[parts.length - 3]);
                    int x2 = Integer.parseInt(parts[parts.length - 2]);
                    int y2 = Integer.parseInt(parts[parts.length - 1]);

                    StringBuilder nameBuilder = new StringBuilder();

                    for (int i = 0; i < parts.length - 4; i++) {
                        if (i > 0) {
                            nameBuilder.append(" ");
                        }
                        nameBuilder.append(parts[i]);
                    }

                    String name = nameBuilder.toString();

                    Shape shape = createShape(name);

                    if (shape != null) {
                        shape.set(x1, y1, x2, y2);

                        pshape[shapeCount] = shape;
                        shapeCount++;
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Помилка читання рядка: " + line);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        updateTable();
    }

    private Shape createShape(String name) {
        switch (name) {
            case "Точка":
                return new PointShape();
            case "Лінія":
                return new LineShape();
            case "Прямокутник":
                return new RectShape();
            case "Еліпс":
                return new EllipseShape();
            case "Лінія з кружечками":
                return new LineOOShape();
            case "Куб":
                return new CubeShape();
            default:
                return null;
        }
    }
}
