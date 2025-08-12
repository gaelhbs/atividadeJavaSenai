import java.io.Serializable;

public class Product implements Serializable {
    private int code;
    private String name;
    private double price;



    private int quantity;
    private String imgPath;

    public Product(String imgPath, double price, int quantity, String name, int code) {
        this.imgPath = imgPath;
        this.price = price;
        this.name = name;
        this.quantity = quantity;
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImgPath() {
        return imgPath;
    }

    public void setImgPath(String imgPath) {
        this.imgPath = imgPath;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Produto{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", price='" + price + '\'' +
                ", imgPath='" + imgPath + '\'' +
                '}';
    }
}
