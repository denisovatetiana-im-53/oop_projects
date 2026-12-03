package lab5;

import java.awt.*;

abstract class Shape {

    protected int x1, y1, x2, y2;

    protected boolean selected = false;

    public void set(int x1, int y1, int x2, int y2) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isSelected() {
        return selected;
    }

    public abstract void show(Graphics2D g2d);

    public abstract void showRubber(Graphics2D g2d);

    public abstract String getName();
}


class PointShape extends Shape {

    @Override
    public void show(Graphics2D g2d) {
        g2d.setColor(selected ? Color.RED : Color.BLACK);
        g2d.fillOval(x1 - 2, y1 - 2, 4, 4);
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        g2d.setColor(Color.BLUE);

        g2d.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[]{5, 5},
                0
        ));

        g2d.drawOval(x1 - 3, y1 - 3, 6, 6);
    }

    @Override
    public String getName() {
        return "Точка";
    }
}


class LineShape extends Shape {

    @Override
    public void show(Graphics2D g2d) {
        g2d.setColor(selected ? Color.RED : Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        g2d.drawLine(x1, y1, x2, y2);
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        g2d.setColor(Color.BLUE);

        g2d.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[]{5, 5},
                0
        ));

        g2d.drawLine(x1, y1, x2, y2);
    }

    @Override
    public String getName() {
        return "Лінія";
    }
}


class RectShape extends Shape {

    private boolean filled = false;

    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    @Override
    public void show(Graphics2D g2d) {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);

        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        g2d.setColor(selected ? Color.RED : Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        if (filled) {
            g2d.fillRect(x, y, width, height);
        } else {
            g2d.drawRect(x, y, width, height);
        }
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        int x = Math.min(x1, x2);
        int y = Math.min(y1, y2);

        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        g2d.setColor(Color.BLUE);

        g2d.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[]{5, 5},
                0
        ));

        g2d.drawRect(x, y, width, height);
    }

    @Override
    public String getName() {
        return "Прямокутник";
    }
}


class EllipseShape extends Shape {

    private boolean filled = false;

    public void setFilled(boolean filled) {
        this.filled = filled;
    }

    @Override
    public void show(Graphics2D g2d) {
        int rx = Math.abs(x2 - x1);
        int ry = Math.abs(y2 - y1);

        g2d.setColor(selected ? Color.RED : Color.BLACK);
        g2d.setStroke(new BasicStroke(2));

        if (filled) {
            g2d.fillOval(x1 - rx, y1 - ry, rx * 2, ry * 2);
        } else {
            g2d.drawOval(x1 - rx, y1 - ry, rx * 2, ry * 2);
        }
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        int rx = Math.abs(x2 - x1);
        int ry = Math.abs(y2 - y1);

        g2d.setColor(Color.BLUE);

        g2d.setStroke(new BasicStroke(
                1,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER,
                10,
                new float[]{5, 5},
                0
        ));

        g2d.drawOval(x1 - rx, y1 - ry, rx * 2, ry * 2);
    }

    @Override
    public String getName() {
        return "Еліпс";
    }
}


class LineOOShape extends Shape {

    private final LineShape line = new LineShape();

    private final EllipseShape circle1 = new EllipseShape();
    private final EllipseShape circle2 = new EllipseShape();

    private final int radius = 6;

    public LineOOShape() {
        circle1.setFilled(false);
        circle2.setFilled(false);
    }

    @Override
    public void set(int x1, int y1, int x2, int y2) {
        super.set(x1, y1, x2, y2);

        line.set(x1, y1, x2, y2);

        circle1.set(x1, y1, x1 + radius, y1 + radius);
        circle2.set(x2, y2, x2 + radius, y2 + radius);
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);

        line.setSelected(selected);
        circle1.setSelected(selected);
        circle2.setSelected(selected);
    }

    @Override
    public void show(Graphics2D g2d) {
        line.show(g2d);
        circle1.show(g2d);
        circle2.show(g2d);
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        line.showRubber(g2d);
        circle1.showRubber(g2d);
        circle2.showRubber(g2d);
    }

    @Override
    public String getName() {
        return "Лінія з кружечками";
    }
}


class CubeShape extends Shape {

    private final RectShape rect1 = new RectShape();
    private final RectShape rect2 = new RectShape();

    private final LineShape line1 = new LineShape();
    private final LineShape line2 = new LineShape();
    private final LineShape line3 = new LineShape();
    private final LineShape line4 = new LineShape();

    public CubeShape() {
        rect1.setFilled(false);
        rect2.setFilled(false);
    }

    @Override
    public void set(int x1, int y1, int x2, int y2) {
        super.set(x1, y1, x2, y2);

        int left = Math.min(x1, x2);
        int top = Math.min(y1, y2);

        int width = Math.abs(x2 - x1);
        int height = Math.abs(y2 - y1);

        int sideWidth = width * 3 / 4;
        int sideHeight = height * 3 / 4;

        int offsetX = width / 4;
        int offsetY = height / 4;

        rect1.set(
                left,
                top + offsetY,
                left + sideWidth,
                top + offsetY + sideHeight
        );

        rect2.set(
                left + offsetX,
                top,
                left + offsetX + sideWidth,
                top + sideHeight
        );

        line1.set(
                left, top + offsetY,
                left + offsetX, top
        );

        line2.set(
                left + sideWidth, top + offsetY,
                left + offsetX + sideWidth, top
        );

        line3.set(
                left, top + offsetY + sideHeight,
                left + offsetX, top + sideHeight
        );

        line4.set(
                left + sideWidth, top + offsetY + sideHeight,
                left + offsetX + sideWidth, top + sideHeight
        );
    }

    @Override
    public void setSelected(boolean selected) {
        super.setSelected(selected);

        rect1.setSelected(selected);
        rect2.setSelected(selected);

        line1.setSelected(selected);
        line2.setSelected(selected);
        line3.setSelected(selected);
        line4.setSelected(selected);
    }

    @Override
    public void show(Graphics2D g2d) {
        rect1.show(g2d);
        rect2.show(g2d);

        line1.show(g2d);
        line2.show(g2d);
        line3.show(g2d);
        line4.show(g2d);
    }

    @Override
    public void showRubber(Graphics2D g2d) {
        rect1.showRubber(g2d);
        rect2.showRubber(g2d);

        line1.showRubber(g2d);
        line2.showRubber(g2d);
        line3.showRubber(g2d);
        line4.showRubber(g2d);
    }

    @Override
    public String getName() {
        return "Куб";
    }
}