package refactored.java;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


public class UserManager {
    private List<User> users = new ArrayList<>();
    private Validator emailValidator;
    private Validator nameValidator;
    private UserStorage storage;
    private NotificationService notificationService;
    private Map<String, DiscountStrategy> discountStrategies;
    private ReportGenerator reportGenerator;
    
    public UserManager(Validator emailValidator, Validator nameValidator,
                       UserStorage storage, NotificationService notificationService,
                       ReportGenerator reportGenerator) {
        this.emailValidator = emailValidator;
        this.nameValidator = nameValidator;
        this.storage = storage;
        this.notificationService = notificationService;
        this.reportGenerator = reportGenerator;
        this.discountStrategies = new HashMap<>();
        initializeDiscountStrategies();
    }
    
    private void initializeDiscountStrategies() {
        discountStrategies.put("admin", new AdminDiscountStrategy());
        discountStrategies.put("premium", new PremiumDiscountStrategy());
        discountStrategies.put("regular", new RegularDiscountStrategy());
    }
    
    public void addUser(String name, String email, String role) {
        if (!nameValidator.validate(name)) {
            System.out.println("Ім'я не може бути порожнім!");
            return;
        }
        
        if (!emailValidator.validate(email)) {
            System.out.println("Невалідний email!");
            return;
        }
        
        User user = new User(name, email, role);
        users.add(user);
        
        storage.save(user);
        
        notificationService.sendWelcome(user);
        
        System.out.println("Користувач додано: " + name);
    }
    
    public double calculateDiscount(User user, double amount) {
        DiscountStrategy strategy = discountStrategies.get(user.getRole());
        if (strategy == null) {
            strategy = new NoDiscountStrategy();
        }
        return strategy.calculateDiscount(amount);
    }
    
    public void addDiscountStrategy(String role, DiscountStrategy strategy) {
        discountStrategies.put(role, strategy);
    }
    
    public void generateReport() {
        reportGenerator.generate(users);
    }
    
    public List<User> getUsers() {
        return users;
    }
    
    public interface Validator {
        boolean validate(String value);
    }
    
    public interface UserStorage {
        void save(User user);
    }
    
    public interface NotificationService {
        void sendWelcome(User user);
    }
    
    public interface DiscountStrategy {
        double calculateDiscount(double amount);
    }
    
    public interface ReportGenerator {
        void generate(List<User> users);
    }
    
    public static class EmailValidator implements Validator {
        @Override
        public boolean validate(String email) {
            String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
            Pattern pattern = Pattern.compile(emailRegex);
            return pattern.matcher(email).matches();
        }
    }
    
    public static class NameValidator implements Validator {
        @Override
        public boolean validate(String name) {
            return name != null && !name.trim().isEmpty();
        }
    }
    
    public static class FileUserStorage implements UserStorage {
        private String filename;
        
        public FileUserStorage(String filename) {
            this.filename = filename;
        }
        
        @Override
        public void save(User user) {
            try {
                FileWriter writer = new FileWriter(filename, true);
                writer.write(user.getName() + "," + user.getEmail() + "," + user.getRole() + "\n");
                writer.close();
                System.out.println("Користувач збережено у файл");
            } catch (IOException e) {
                System.out.println("Помилка запису у файл: " + e.getMessage());
            }
        }
    }
    
    public static class EmailNotificationService implements NotificationService {
        @Override
        public void sendWelcome(User user) {
            System.out.println("Відправка email на " + user.getEmail());
            System.out.println("Тема: Ласкаво просимо!");
            System.out.println("Привіт, " + user.getName() + "! Вітаємо в системі.");
        }
    }
    
    public static class ConsoleReportGenerator implements ReportGenerator {
        @Override
        public void generate(List<User> users) {
            System.out.println("=== ЗВІТ ПРО КОРИСТУВАЧІВ ===");
            for (User user : users) {
                System.out.println("Ім'я: " + user.getName());
                System.out.println("Email: " + user.getEmail());
                System.out.println("Роль: " + user.getRole());
                System.out.println("---");
            }
            System.out.println("Всього користувачів: " + users.size());
        }
    }
    
    
    public static class AdminDiscountStrategy implements DiscountStrategy {
        @Override
        public double calculateDiscount(double amount) {
            return amount * 0.2; 
        }
    }
    
    public static class PremiumDiscountStrategy implements DiscountStrategy {
        @Override
        public double calculateDiscount(double amount) {
            return amount * 0.15; 
        }
    }
    
    public static class RegularDiscountStrategy implements DiscountStrategy {
        @Override
        public double calculateDiscount(double amount) {
            return amount * 0.05;
        }
    }
    
    public static class NoDiscountStrategy implements DiscountStrategy {
        @Override
        public double calculateDiscount(double amount) {
            return 0;
        }
    }
    
    public static class VipDiscountStrategy implements DiscountStrategy {
        @Override
        public double calculateDiscount(double amount) {
            return amount * 0.3; // 30%
        }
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
