package nimonscooked.model.item;

/**
 * Class untuk merepresentasikan bahan makanan (Ingredient).
 */
public class Ingredient extends Item {
    private IngredientType type;
    private IngredientState state;

    public Ingredient(IngredientType type) {
        super(type.name());
        this.type = type;
        this.state = IngredientState.RAW; // Default state adalah RAW
    }

    public IngredientType getType() {
        return type;
    }

    public IngredientState getState() {
        return state;
    }

    public void setState(IngredientState state) {
        this.state = state;
    }

    @Override
    public Item clone() {
        Ingredient clone = new Ingredient(this.type);
        clone.setState(this.state);
        return clone;
    }

    @Override
    public String getDisplayInfo() {
        return name + " (" + state + ")";
    }
}