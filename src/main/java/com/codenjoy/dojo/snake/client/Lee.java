package com.codenjoy.dojo.snake.client;

import com.codenjoy.dojo.services.Point;
import java.util.*;
import java.util.stream.Collectors;

public class Lee {
    private static final int OBSTACLE = -1;
    private static final int FREE = 0;

    private final int sizeX;
    private final int sizeY;
    private final int[][] board;

    public Lee(int sizeX, int sizeY) {
        this.board = new int[sizeY][sizeX];
        this.sizeX = sizeX;
        this.sizeY = sizeY;
    }

    private boolean isOnBoard(Point1 pt) {
        return pt.x >= 0 && pt.x < sizeX && pt.y >= 0 && pt.y < sizeY;
    }

    private void clearBoard() {
        for (int y = 0; y < sizeY; y++) {
            Arrays.fill(board[y], FREE);
        }
    }

    private void mark(Point1 pt, int value) {
        board[pt.y][pt.x] = value;
    }

    private int at(Point1 pt) {
        return board[pt.y][pt.x];
    }

    public void setBarriers(int x, int y) {
        board[y][x] = OBSTACLE;
    }

    public Optional<List<Point1>> trace(Point start, Point finish, List<Point> obstacles) {
        return trace(new Point1(start), new Point1(finish), obstacles);
    }

    public Optional<List<Point1>> trace(Point1 start, Point1 goal, List<Point> obstacles) {
        clearBoard();
        obstacles.forEach(o -> mark(new Point1(o.getX(), o.getY()), OBSTACLE));

        Queue<Point1> queue = new ArrayDeque<>();
        queue.add(start);
        mark(start, 1);

        boolean found = false;
        while (!queue.isEmpty()) {
            Point1 current = queue.poll();
            int step = at(current);

            for (Point1 next : neighbours(current)) {
                if (at(next) == FREE) {
                    mark(next, step + 1);
                    queue.add(next);
                    if (next.equals(goal)) {
                        found = true;
                        break;
                    }
                }
            }
            if (found) break;
        }

        if (!found) return Optional.empty();

        List<Point1> path = new ArrayList<>();
        Point1 curr = goal;
        path.add(goal);
        while (!curr.equals(start)) {
            for (Point1 n : neighbours(curr)) {
                if (at(n) == at(curr) - 1) {
                    curr = n;
                    path.add(curr);
                    break;
                }
            }
        }

        Collections.reverse(path);
        return Optional.of(path);
    }

    private List<Point1> neighbours(Point1 pt) {
        List<Point1> list = new ArrayList<>(4);
        if (isOnBoard(Point1.of(pt.x - 1, pt.y))) list.add(Point1.of(pt.x - 1, pt.y));
        if (isOnBoard(Point1.of(pt.x + 1, pt.y))) list.add(Point1.of(pt.x + 1, pt.y));
        if (isOnBoard(Point1.of(pt.x, pt.y - 1))) list.add(Point1.of(pt.x, pt.y - 1));
        if (isOnBoard(Point1.of(pt.x, pt.y + 1))) list.add(Point1.of(pt.x, pt.y + 1));
        return list.stream().filter(p -> at(p) != OBSTACLE).collect(Collectors.toList());
    }
}
