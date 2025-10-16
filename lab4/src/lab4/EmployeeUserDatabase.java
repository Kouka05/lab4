package lab4;

import java.io.*;
import java.util.Scanner;

public class EmployeeUserDatabase {
    private EmployeeUser[] records;
    private String filename;
    private int size;

    public EmployeeUserDatabase(String filename) {
        this.filename = filename;
        this.records = new EmployeeUser[10]; // Initial capacity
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
                    EmployeeUser record = createRecordFrom(line);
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

    public EmployeeUser createRecordFrom(String line) {
        String[] parts = line.split(",");
        if (parts.length == 5) {
            return new EmployeeUser(parts[0].trim(), parts[1].trim(), parts[2].trim(), 
                                  parts[3].trim(), parts[4].trim());
        }
        return null;
    }

    public EmployeeUser[] returnAllRecords() {
        EmployeeUser[] result = new EmployeeUser[size];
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

    public EmployeeUser getRecord(String key) {
        for (int i = 0; i < size; i++) {
            if (records[i].getSearchKey().equals(key)) {
                return records[i];
            }
        }
        return null;
    }

    public void insertRecord(EmployeeUser record) {
        if (size == records.length) {
            // Resize array
            EmployeeUser[] newArray = new EmployeeUser[records.length * 2];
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
                // Shift elements to the left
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
