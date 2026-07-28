package service;

import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class UserService {
    private static final String DATA_FOLDER;
    static {
        String baseDir = System.getProperty("user.dir");
        if (baseDir.endsWith("src" + java.io.File.separator + "app") || baseDir.endsWith("src/app")) {
            baseDir = new java.io.File(baseDir).getParentFile().getParent();
        } else if (baseDir.endsWith("src")) {
            baseDir = new java.io.File(baseDir).getParent();
        }
        DATA_FOLDER = baseDir + java.io.File.separator + "src" + java.io.File.separator + "data" + java.io.File.separator;
    }
    private static final String FILE_PATH = DATA_FOLDER + "users.txt";

    public boolean register(String name, String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            System.out.println("Email or password cannot be empty.");
            return false;
        }
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Email format should be valid.");
            return false;
        }

        ArrayList<User> users = loadUsers();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                System.out.println("Email already exists.");
                return false;
            }
        }

        User newUser = new User(name, email, password);
        users.add(newUser);
        saveUsers(users);
        return true;
    }

    public User login(String email, String password) {
        ArrayList<User> users = loadUsers();
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email.trim()) && user.getPassword().equals(password.trim())) {
                return user;
            }
        }
        System.out.println("Invalid Email or Password.");
        return null;
    }

    public ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        java.io.File file = new java.io.File(FILE_PATH);
        
        System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        System.out.println("Exists:\n" + file.exists());
        
        if (!file.exists()) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String email = parts[0].trim();
                    String password = parts[1].trim();
                    String name = parts[2].trim();
                    User user = new User(name, email, password);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading users: " + e.getMessage());
        }
        
        return users;
    }

    public void saveUsers(ArrayList<User> users) {
        java.io.File file = new java.io.File(FILE_PATH);
        
        System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        System.out.println("Exists:\n" + file.exists());

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (User user : users) {
                writer.write(user.getEmail() + "," + user.getPassword() + "," + user.getName());
                writer.newLine();
            }
            writer.flush();
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }

        System.out.println("Exists:\n" + file.exists());
    }
}

