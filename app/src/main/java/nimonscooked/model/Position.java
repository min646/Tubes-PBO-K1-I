package nimonscooked.model;

import java.util.Objects;

/**
 * Value Object representing a position on the grid
 */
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
    
    /**
     * Check if this position is adjacent to another
     */
    public boolean isAdjacent(Position other) {
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        
        // Adjacent means exactly 1 tile away (not diagonal)
        return (dx == 1 && dy == 0) || (dx == 0 && dy == 1);
    }
    
    /**
     * Get position adjacent in a direction
     */
    public Position getAdjacentPosition(Direction dir) {
        return new Position(x + dir.getDx(), y + dir.getDy());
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
        return "(" + x + ", " + y + ")";
    }
}