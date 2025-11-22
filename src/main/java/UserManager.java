package main.java;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


public class UserManager {
    private List<User> users = new ArrayList<>();
    
    
    public void addUser(String name, String email, String role) {
        if (!isValidEmail(email)) {
            System.out.println("Невалідний email!");
            return;
        }
        
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Ім'я не може бути порожнім!");
            return;
        }
        
        User user = new User(name, email, role);
        users.add(user);
        
        saveToFile(user);
        
        sendWelcomeEmail(user);
        
        System.out.println("Користувач додано: " + name);
    }
    
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        Pattern pattern = Pattern.compile(emailRegex);
        return pattern.matcher(email).matches();
    }
    
    private void saveToFile(User user) {
        try {
            FileWriter writer = new FileWriter("users.txt", true);
            writer.write(user.getName() + "," + user.getEmail() + "," + user.getRole() + "\n");
            writer.close();
            System.out.println("Користувач збережено у файл");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл: " + e.getMessage());
        }
    }
    
    private void sendWelcomeEmail(User user) {
        System.out.println("Відправка email на " + user.getEmail());
        System.out.println("Тема: Ласкаво просимо!");
        System.out.println("Привіт, " + user.getName() + "! Вітаємо в системі.");
    }
    
    public double calculateDiscount(User user, double amount) {
        String role = user.getRole();
        
        if (role.equals("admin")) {
            return amount * 0.2; 
        } else if (role.equals("premium")) {
            return amount * 0.15; 
        } else if (role.equals("regular")) {
            return amount * 0.05; 
        } else {
            return 0; 
        }
    }
    
    public void generateReport() {
        System.out.println("=== ЗВІТ ПРО КОРИСТУВАЧІВ ===");
        for (User user : users) {
            System.out.println("Ім'я: " + user.getName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Роль: " + user.getRole());
            System.out.println("---");
        }
        System.out.println("Всього користувачів: " + users.size());
    }
    
    public List<User> getUsers() {
        return users;
    }
    

    public static class User {
        private String name;
        private String email;
        private String role;
        
        public User(String name, String email, String role) {
            this.name = name;
            this.email = email;
            this.role = role;
        }
        
        public String getName() {
            return name;
        }
        
        public String getEmail() {
            return email;
        }
        
        public String getRole() {
            return role;
        }
    }
}
