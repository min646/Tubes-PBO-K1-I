package nimonscooked.model;
import nimonscooked.model.item.Item;
public class Tile {
    private final Position position;
    private final TileType type; // Final agar peta tidak berubah sembarangan
    private Item itemOnTile;

    public Tile(Position position, TileType type) {
        this.position = position;
        this.type = type;
        this.itemOnTile = null;
    }

    public boolean isWalkable() {
        return type.isWalkable();
    }

    public boolean placeItem(Item item) {
        if (!isWalkable()) {
            return false; // Gagal: Tidak bisa taruh di tembok/station
        }
        if (this.itemOnTile != null) {
            return false; // Gagal: Sudah ada item
        }
        this.itemOnTile = item;
        return true; // Berhasil
    }

    public Item removeItem() {
        Item temp = this.itemOnTile;
        this.itemOnTile = null;
        return temp;
    }

    public Item getItem() {
        return itemOnTile;
    }

    public boolean hasItem() {
        return itemOnTile != null;
    }

    public Position getPosition() {
        return position;
    }

    public TileType getType() {
        return type;
    }

    @Override
    public String toString() {
        // Membantu debugging posisi item
        String itemStr = (itemOnTile != null) ? " with " + itemOnTile.getName() : "";
        return type + " at " + position + itemStr;
    }
}
