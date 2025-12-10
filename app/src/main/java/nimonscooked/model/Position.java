package nimonscooked.model;

import java.util.Objects;

public class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    //Logic movement untuk chef
    public Position getAdjacentPosition(Direction dir) {
        return new Position(this.x + dir.getDx(), this.y + dir.getDy());
    }

    public boolean isAdjacent(Position other) {
        int deltaX = Math.abs(this.x - other.x);
        int deltaY = Math.abs(this.y - other.y);
        // Bersebelahan jika total selisih jarak adalah 1 (tidak diagonal)
        return (deltaX + deltaY) == 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Pos(" + x + "," + y + ")";
    }
}
