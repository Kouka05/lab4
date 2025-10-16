package lab4;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class CustomerProductDatabase {
    private CustomerProduct[] records;
    private String filename;
    private int size;

    public CustomerProductDatabase(String filename) {
        this.filename = filename;
        this.records = new CustomerProduct[10];
        this.size = 0;
        readFromFile();
    }

    public void readFromFile() {
        try {
            File file = new File(filename);
            if (!file.exists()) {
                return;
            }
            
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (!line.isEmpty()) {
                    CustomerProduct record = createRecordFrom(line);
                    if (record != null) {
                        insertRecord(record);
                    }
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filename);
        }
    }

    public CustomerProduct createRecordFrom(String line) {
        String[] parts = line.split(",");
        if (parts.length == 4) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate purchaseDate = LocalDate.parse(parts[2].trim(), formatter);
            CustomerProduct customerProduct = new CustomerProduct(parts[0].trim(), parts[1].trim(), purchaseDate);
            customerProduct.setPaid(Boolean.parseBoolean(parts[3].trim()));
            return customerProduct;
        }
        return null;
    }

    public CustomerProduct[] returnAllRecords() {
        CustomerProduct[] result = new CustomerProduct[size];
        for (int i = 0; i < size; i++) {
            result[i] = records[i];
        }
        return result;
    }

    public boolean contains(String key) {
        for (int i = 0; i < size; i++) {
            if (records[i].getSearchKey().equals(key)) {
                return true;
            }
        }
        return false;
    }

    public CustomerProduct getRecord(String key) {
        for (int i = 0; i < size; i++) {
            if (records[i].getSearchKey().equals(key)) {
                return records[i];
            }
        }
        return null;
    }

    public void insertRecord(CustomerProduct record) {
        if (size == records.length) {
            CustomerProduct[] newArray = new CustomerProduct[records.length * 2];
            for (int i = 0; i < size; i++) {
                newArray[i] = records[i];
            }
            records = newArray;
        }
        records[size++] = record;
    }

    public void deleteRecord(String key) {
        for (int i = 0; i < size; i++) {
            if (records[i].getSearchKey().equals(key)) {
                for (int j = i; j < size - 1; j++) {
                    records[j] = records[j + 1];
                }
                records[--size] = null;
                break;
            }
        }
    }

    public void saveToFile() {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(filename));
            for (int i = 0; i < size; i++) {
                writer.println(records[i].lineRepresentation());
            }
            writer.close();
        } catch (IOException e) {
            System.out.println("Error saving to file: " + e.getMessage());
        }
    }
}