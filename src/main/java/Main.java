package main.java;

public class Main {
    public static void main(String[] args) {
        UserManager userManager = new UserManager();
        
        System.out.println("=== ДЕМОНСТРАЦІЯ КОДУ З ПОРУШЕННЯМИ SOLID ===\n");
        
        userManager.addUser("Іван Петренко", "ivan@example.com", "admin");
        System.out.println();
        
        userManager.addUser("Марія Коваль", "maria@example.com", "premium");
        System.out.println();
        
        userManager.addUser("Петро Сидоренко", "petro@example.com", "regular");
        System.out.println();
        
        userManager.addUser("Олена Шевченко", "invalid-email", "regular");
        System.out.println();
        
        userManager.generateReport();
        System.out.println();
        
        System.out.println("=== РОЗРАХУНОК ЗНИЖОК ===");
        for (UserManager.User user : userManager.getUsers()) {
            double discount = userManager.calculateDiscount(user, 1000);
            System.out.println(user.getName() + " (" + user.getRole() + "): знижка " + discount + " грн");
        }
    }
}
