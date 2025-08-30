package com.codenjoy.dojo.snake.client;

import com.codenjoy.dojo.client.Solver;
import com.codenjoy.dojo.client.WebSocketRunner;
import com.codenjoy.dojo.services.Dice;
import com.codenjoy.dojo.services.Direction;
import com.codenjoy.dojo.services.Point;
import com.codenjoy.dojo.services.RandomDice;

import java.util.List;
import java.util.Optional;

public class YourSolver implements Solver<Board> {

    public YourSolver(Dice dice) {
    }

    @Override
    public String get(Board board) {
        if (board.isGameOver()) {
            return Direction.UP.toString();
        }

        List<Point> snake = board.getSnake();
        List<Point> walls = board.getWalls();
        List<Point> barriers = board.getBarriers();

        Point apple = board.getApples().isEmpty() ? null : board.getApples().get(0);
        Point stone = board.getStones().isEmpty() ? null : board.getStones().get(0);

        int sizeX = walls.stream().mapToInt(Point::getX).max().orElse(0) + 1;
        int sizeY = walls.stream().mapToInt(Point::getY).max().orElse(0) + 1;

        Lee lee = new Lee(sizeX, sizeY);

        Point tail = snake.get(snake.size() - 1);
        for (Point b : barriers) {
            if (!(b.getX() == tail.getX() && b.getY() == tail.getY())) {
                lee.setBarriers(b.getX(), board.inversionY(b.getY()));
            }
        }

        Point head = board.getHead();
        int snakeLength = snake.size();

        Point target = chooseTarget(snakeLength, apple, stone);
        if (target == null) {
            return safeFallbackDirection(head, snake, barriers).toString();
        }

        Optional<List<Point1>> path = lee.trace(head, target, barriers);
        return path.map(p -> toDirection(p.get(1), head, barriers, tail))
                .orElseGet(() -> safeFallbackDirection(head, snake, barriers))
                .toString();
    }

    private Point chooseTarget(int snakeLength, Point apple, Point stone) {
        if (snakeLength < 45 && apple != null) {
            return apple;
        }
        return stone != null ? stone : apple;
    }

    private Direction toDirection(Point1 next, Point head, List<Point> barriers, Point tail) {
        int dx = next.x - head.getX();
        int dy = next.y - head.getY();

        Direction primary = (dx < 0) ? Direction.LEFT :
                (dx > 0) ? Direction.RIGHT :
                        (dy > 0) ? Direction.UP : Direction.DOWN;

        return isBlocked(next, barriers, tail) ? findSafeDirection(head, barriers, primary, tail) : primary;
    }

    private boolean isBlocked(Point1 point, List<Point> barriers, Point tail) {
        return barriers.stream().anyMatch(b -> b.getX() == point.x && b.getY() == point.y)
                && !(point.x == tail.getX() && point.y == tail.getY());
    }

    private Direction findSafeDirection(Point head, List<Point> barriers, Direction preferred, Point tail) {
        for (Direction dir : List.of(preferred, Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)) {
            Point1 next = moveInDirection(head, dir);
            if (!isBlocked(next, barriers, tail)) {
                return dir;
            }
        }
        return Direction.UP;
    }

    private Point1 moveInDirection(Point p, Direction dir) {
        return switch (dir) {
            case LEFT -> new Point1(p.getX() - 1, p.getY());
            case RIGHT -> new Point1(p.getX() + 1, p.getY());
            case UP -> new Point1(p.getX(), p.getY() + 1);
            case DOWN -> new Point1(p.getX(), p.getY() - 1);
            case ACT, STOP -> null;
        };
    }

    private Direction safeFallbackDirection(Point head, List<Point> snake, List<Point> barriers) {
        Point tail = snake.get(snake.size() - 1);
        int dx = Integer.compare(tail.getX(), head.getX());
        int dy = Integer.compare(tail.getY(), head.getY());

        if (Math.abs(dx) > Math.abs(dy)) {
            return dx < 0 ? Direction.LEFT : Direction.RIGHT;
        } else {
            return dy < 0 ? Direction.DOWN : Direction.UP;
        }
    }

    public static void main(String[] args) {
        WebSocketRunner.runClient(
                "http://165.227.150.31/codenjoy-contest/board/player/i6auolje3vddvd93zuyk?code=9177295634240228189",
                new YourSolver(new RandomDice()),
                new Board());
    }
}
