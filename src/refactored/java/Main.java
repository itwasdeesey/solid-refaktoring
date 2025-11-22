package refactored.java;

import refactored.java.UserManager.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== ДЕМОНСТРАЦІЯ РЕФАКТОРЕННОГО КОДУ (SOLID) ===\n");
        
        Validator emailValidator = new EmailValidator();
        Validator nameValidator = new NameValidator();
        UserStorage storage = new FileUserStorage("users_refactored.txt");
        NotificationService notificationService = new EmailNotificationService();
        ReportGenerator reportGenerator = new ConsoleReportGenerator();
        
        UserManager userManager = new UserManager(
            emailValidator,
            nameValidator,
            storage,
            notificationService,
            reportGenerator
        );
        
        userManager.addUser("Іван Петренко", "ivan@example.com", "admin");
        System.out.println();
        
        userManager.addUser("Марія Коваль", "maria@example.com", "premium");
        System.out.println();
        
        userManager.addUser("Петро Сидоренко", "petro@example.com", "regular");
        System.out.println();
        
        userManager.addUser("Олена Шевченко", "invalid-email", "regular");
        System.out.println();
        
        System.out.println("=== ДОДАВАННЯ НОВОЇ СТРАТЕГІЇ (OCP) ===");
        userManager.addDiscountStrategy("vip", new VipDiscountStrategy());
        userManager.addUser("Анна Мельник", "anna@example.com", "vip");
        System.out.println();
        
        userManager.generateReport();
        System.out.println();
        
        System.out.println("=== РОЗРАХУНОК ЗНИЖОК ===");
        for (UserManager.User user : userManager.getUsers()) {
            double discount = userManager.calculateDiscount(user, 1000);
            System.out.println(user.getName() + " (" + user.getRole() + "): знижка " + discount + " грн");
        }
        
        System.out.println("\n=== ПЕРЕВАГИ РЕФАКТОРИНГУ ===");
        System.out.println("✓ SRP: Кожен клас має одну відповідальність");
        System.out.println("✓ OCP: Легко додати нову стратегію знижок або тип звіту");
        System.out.println("✓ DIP: Залежність від абстракцій, легко замінити реалізацію");
        System.out.println("✓ Код легше тестувати та підтримувати");
    }
}
