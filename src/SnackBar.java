
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class SnackBar {
    private static List<Product> products = new ArrayList<>();
    private static final String IMAGES_FOLDER = "images/";
    private static final String PRODUCTS_FILE = "products.dat";
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadProducts();
        int option;

        do {
            menu();
                option = scanner.nextInt();
                scanner.nextLine();

            switch (option) {
                case 1:
                    registerProduct();
                    break;
                case 2:
                    editProduct();
                    break;
                case 3:
                    deleteProduct();
                    break;
                case 4:
                    addStock();
                    break;
                case 5:
                    listProducts();
                    break;
                case 6:
                    sellProduct();
                    break;
                case 0:
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        } while (option != 0);

        scanner.close();
    }

    private static void menu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1 - Register Product");
        System.out.println("2 - Edit");
        System.out.println("3 - Delete");
        System.out.println("4 - Add Stock");
        System.out.println("5 - List");
        System.out.println("6 - Sell");
        System.out.println("0 - Exit");
        System.out.print("Choose an option: ");
    }

    private static void registerProduct() {
        System.out.println("\n--- PRODUCT REGISTRATION ---");
        System.out.print("Enter the product code: ");
        int code = scanner.nextInt();
        scanner.nextLine();

        if (findProduct(code) != null) {
            System.out.println("Error: A product with this code already exists.");
            return;
        }

        System.out.println("Enter the product name: ");
        String name = scanner.nextLine();
        if (name.isEmpty()) {
            System.out.println("Error: Product name cannot be empty.");
            return;
        }

        System.out.print("Enter the price: ");
        double price = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Enter the image path (full path): ");
        String path = scanner.nextLine();

        String newPath = copyImage(path);
        if (Objects.equals(newPath, null)) {
            System.out.println("Error copying the image. The product will be registered without an image.");
            newPath = "";
        }

        Product newProduct = new Product(newPath, price, 1, name, code);
        products.add(newProduct);
        saveProducts();
        System.out.println("Product registered successfully!");
    }

    private static void editProduct() {
        System.out.println("\n--- EDIT PRODUCT ---");
        System.out.print("Enter the code of the product to edit: ");
        int code = scanner.nextInt();
        scanner.nextLine();

        Product product = findProduct(code);
        if (Objects.equals(product, null)) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("Product found: " + product.getName());

        System.out.println("Input a new price (current: R$ " + product.getPrice() + "): ");
        double newPriceInput = scanner.nextDouble();
        scanner.nextLine();
        if (newPriceInput > 0) {
            product.setPrice(newPriceInput);
        } else {
            System.out.println("Invalid price. The previous price will be kept.");
        }

        System.out.print("New image path (" + product.getImgPath() + "): ");
        String newOriginalPath = scanner.nextLine();
        if (!newOriginalPath.isEmpty()) {
            String newImagePath = copyImage(newOriginalPath);
            if (newImagePath != null) {
                product.setImgPath(newImagePath);
            } else {
                System.out.println("Error copying new image. The previous path will be kept.");
            }
        }
        saveProducts();
        System.out.println("Product updated successfully!");
    }

    private static void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");
        System.out.print("Enter the code of the product to delete: ");
        int code = scanner.nextInt();
        scanner.nextLine();

        Product productToDelete = findProduct(code);
        if (productToDelete != null) {
            products.remove(productToDelete);
            saveProducts();
            System.out.println("Product deleted successfully!");
        } else {
            System.out.println("Product not found.");
        }
    }

    private static void addStock() {
        System.out.println("\n--- ADD STOCK ---");
        System.out.print("Enter the product code: ");
        int code = scanner.nextInt();
        scanner.nextLine();

        Product product = findProduct(code);
        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Enter quantity to add: ");
        int addQty = scanner.nextInt();
        scanner.nextLine();

        if (addQty <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }

        product.setQuantity(product.getQuantity() + addQty);
        saveProducts();
        System.out.println("Stock updated successfully! New quantity: " + product.getQuantity());
    }

    private static void listProducts() {
        System.out.println("\n--- PRODUCT LIST ---");
        if (products.isEmpty()) {
            System.out.println("No products registered.");
        } else {
            for (Product product : products) {
                System.out.println("Code: " + product.getCode() +
                        ", Name: " + product.getName() +
                        ", Price: R$ " + product.getPrice() +
                        ", Image Path: " + product.getImgPath() +
                        ", Quantity: " + product.getQuantity());
            }
        }
    }

    private static void sellProduct() {
        System.out.println("\n--- NEW ORDER ---");

        List<Product> cart = new ArrayList<>();
        List<Integer> cartQuantities = new ArrayList<>();
        double total = 0;

        while (true) {
            System.out.print("Enter the product code (or 0 to finish): ");
            int code = scanner.nextInt();
            scanner.nextLine();

            if (code == 0) break;

            Product product = findProduct(code);
            if (product == null) {
                System.out.println("Product not found.");
                continue;
            }

            System.out.print("Enter the quantity: ");
            int quantity = scanner.nextInt();
            scanner.nextLine();

            if (quantity <= 0) {
                System.out.println("Invalid quantity.");
                continue;
            }
            if (quantity > product.getQuantity()) {
                System.out.println("Not enough stock. Available: " + product.getQuantity());
                continue;
            }

            cart.add(product);
            cartQuantities.add(quantity);
            total += product.getPrice() * quantity;
            System.out.println("Added to cart: " + product.getName() + " x" + quantity);
        }

        if (cart.isEmpty()) {
            System.out.println("No products in order.");
            return;
        }

        System.out.println("\n--- ORDER ---");
        for (int i = 0; i < cart.size(); i++) {
            Product p = cart.get(i);
            int qty = cartQuantities.get(i);
            System.out.printf("%s (R$ %.2f) x%d = R$ %.2f\n", p.getName(), p.getPrice(), qty, p.getPrice() * qty);
        }
        System.out.printf("TOTAL: R$ %.2f\n", total);

        System.out.print("Confirm order? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("y")) {
            for (int i = 0; i < cart.size(); i++) {
                Product p = cart.get(i);
                int qty = cartQuantities.get(i);
                p.setQuantity(p.getQuantity() - qty);
            }
            saveProducts();
            System.out.println("Order confirmed and stock updated!");
        } else {
            System.out.println("Order cancelled.");
        }
    }

    private static Product findProduct(int code) {
        for (Product p : products) {
            if (p.getCode() == code) {
                return p;
            }
        }
        return null;
    }

    private static String copyImage(String originalPath) {
        Path source = Paths.get(originalPath);
        if (!Files.exists(source)) {
            System.out.println("The image file was not found at the specified path: " + originalPath);
            return null;
        }
        try {
            Path destinationFolder = Paths.get(IMAGES_FOLDER);
            if (!Files.exists(destinationFolder)) {
                Files.createDirectories(destinationFolder);
            }

            String fileName = source.getFileName().toString();
            Path destination = Paths.get(IMAGES_FOLDER + fileName);
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
            return destination.toString();
        } catch (IOException e) {
            System.err.println("Error copying the image: " + e.getMessage());
            return null;
        }
    }

    private static void saveProducts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRODUCTS_FILE))) {
            oos.writeObject(products);
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadProducts() {
        File file = new File(PRODUCTS_FILE);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            products = (List<Product>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
    }
}