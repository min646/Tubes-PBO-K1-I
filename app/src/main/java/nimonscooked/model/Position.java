package nimonscooked.model;

import java.util.Objects;

// Value object untuk represent posisi di grid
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
    
    // Cek apakah posisi ini adjacent dengan yang lain
    public boolean isAdjacent(Position other) {
        int dx = Math.abs(this.x - other.x);
        int dy = Math.abs(this.y - other.y);
        
        // Adjacent = 1 tile away (bukan diagonal)
        return (dx == 1 && dy == 0) || (dx == 0 && dy == 1);
    }
    
    // Dapatkan posisi adjacent ke arah tertentu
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