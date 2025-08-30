package com.codenjoy.dojo.snake.client;

import com.codenjoy.dojo.services.Point;

public class Point1 {
    public final int x;
    public final int y;

    public Point1(Point p) {
        this(p.getX(), p.getY());
    }

    public Point1(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public static Point1 of(int x, int y) {
        return new Point1(x, y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Point1)) return false;
        Point1 point = (Point1) o;
        return x == point.x && y == point.y;
    }

    @Override
    public int hashCode() {
        return (x * 31) + y;
    }

    @Override
    public String toString() {
        return String.format("[%d, %d]", x, y);
    }
}
