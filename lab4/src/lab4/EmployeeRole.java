
package lab4;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class EmployeeRole {
    private ProductDatabase productsDatabase;
    private CustomerProductDatabase customerProductDatabase;

    // Constructor - initializes product and customer product databases

    public EmployeeRole() {
        this.productsDatabase = new ProductDatabase("Products.txt");
        this.customerProductDatabase = new CustomerProductDatabase("CustomersProducts.txt");
    }

    // Adds new product if ID doesn't exist

    public void addProduct(String productID, String productName, String manufacturerName, 
                          String supplierName, int quantity) {
        if (!productsDatabase.contains(productID)) {
            Product newProduct = new Product(productID, productName, manufacturerName, 
                                           supplierName, quantity, 0.0f);
            productsDatabase.insertRecord(newProduct);
            productsDatabase.saveToFile();
        }
    }

    // Returns all product records

    public Product[] getListOfProducts() {
        return productsDatabase.returnAllRecords();
    }

    // Returns all purchase records

    public CustomerProduct[] getListOfPurchasingOperations() {
        return customerProductDatabase.returnAllRecords();
    }

    // Processes product purchase - reduces quantity and records purchase

    public boolean purchaseProduct(String customerSSN, String productID, LocalDate purchaseDate) {
        Product product = productsDatabase.getRecord(productID);
        if (product == null || product.getQuantity() == 0) {
            return false;
        }

        product.setQuantity(product.getQuantity() - 1);

        CustomerProduct purchase = new CustomerProduct(customerSSN, productID, purchaseDate);
        customerProductDatabase.insertRecord(purchase);

        productsDatabase.saveToFile();
        customerProductDatabase.saveToFile();

        return true;
    }

    // Processes product return within 14 days

    public double returnProduct(String customerSSN, String productID, LocalDate purchaseDate, LocalDate returnDate) {
        if (returnDate.isBefore(purchaseDate)) {
            return -1;
        }

        Product product = productsDatabase.getRecord(productID);
        if (product == null) {
            return -1;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String searchKey = customerSSN + "," + productID + "," + purchaseDate.format(formatter);

        if (!customerProductDatabase.contains(searchKey)) {
            return -1;
        }

        long daysBetween = ChronoUnit.DAYS.between(purchaseDate, returnDate);
        if (daysBetween > 14) {
            return -1;
        }

        product.setQuantity(product.getQuantity() + 1);
        customerProductDatabase.deleteRecord(searchKey);

        productsDatabase.saveToFile();
        customerProductDatabase.saveToFile();

        return product.getPrice();
    }

    // Marks a purchase as paid

    public boolean applyPayment(String customerSSN, LocalDate purchaseDate) {
        CustomerProduct[] allRecords = customerProductDatabase.returnAllRecords();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        for (int i = 0; i < allRecords.length; i++) {
            CustomerProduct record = allRecords[i];
            if (record.getCustomerSSN().equals(customerSSN) && 
                record.getPurchaseDate().equals(purchaseDate) && 
                !record.isPaid()) {
                record.setPaid(true);
                customerProductDatabase.saveToFile();
                return true;
            }
        }
        return false;
    }

    
    // Saves all changes to files

    public void logout() {
        productsDatabase.saveToFile();
        customerProductDatabase.saveToFile();
    }

}




