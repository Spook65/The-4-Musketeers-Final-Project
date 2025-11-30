package FinalProject;

public class ShopItem {
    private final String name;
    private final int weight;
    private final int price;

    public ShopItem(String name, int weight, int price) {
        this.name = name;
        this.weight = weight;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getWeight() {
        return weight;
    }

    public int getPrice() {
        return price;
    }
}
