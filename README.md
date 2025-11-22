# Рефакторинг коду з порушенням SOLID принципів


## 📋 Зміст
1. [Опис проекту](#опис-проекту)
2. [Структура проекту](#структура-проекту)
3. [Код "ДО" рефакторингу](#код-до-рефакторингу)
4. [Виявлені порушення SOLID](#виявлені-порушення-solid)
5. [Код "ПІСЛЯ" рефакторингу](#код-після-рефакторингу)
6. [Детальний опис змін](#детальний-опис-змін)
7. [Висновки](#висновки)

---

## 📖 Опис проекту

Цей проект демонструє процес рефакторингу коду, який порушує принципи SOLID. 

**Мета роботи:**
- Ідентифікувати "запахи коду" (code smells)
- Виявити порушення принципів SOLID
- Провести рефакторинг коду
- Обґрунтувати внесені зміни

---

## 📁 Структура проекту

```
smjava/
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── UserManager.java  # Код ДО рефакторингу (з порушеннями)
│   │       └── Main.java         # Демонстрація роботи
│   └── refactored/
│       └── java/
│           ├── UserManager.java  # Код ПІСЛЯ рефакторингу (з виправленнями)
│           └── Main.java         # Демонстрація рефакторенного коду
└── README.md
```

---

## 🔴 Код "ДО" рефакторингу

### Файл: `src/main/java/UserManager.java`

Клас `UserManager` об'єднує в собі занадто багато відповідальностей і має очевидні порушення SOLID принципів.

**Основні проблеми:**
- Клас виконує 6+ різних обов'язків
- Жорстка залежність від конкретних реалізацій
- Неможливість розширення без модифікації коду
- Порушення інкапсуляції та модульності

---

## ⚠️ Виявлені порушення SOLID

### 1. 🚫 Порушення SRP (Single Responsibility Principle)

**Принцип:** *Клас повинен мати лише одну причину для зміни.*

**Порушення в коді:**

Клас `UserManager` виконує **занадто багато обов'язків:**

1. **Управління користувачами** (додавання, зберігання списку)
2. **Валідація даних** (перевірка email, імені)
3. **Збереження у файл** (запис у `users.txt`)
4. **Відправка email-повідомлень** (вітальний лист)
5. **Розрахунок знижок** (бізнес-логіка)
6. **Генерація звітів** (форматування виводу)


**Проблеми:**
- ❌ Клас змінюватиметься при зміні будь-якої з цих відповідальностей
- ❌ Важко тестувати окремі функції
- ❌ Порушується принцип модульності
- ❌ Складно підтримувати і розширювати

**Приклади причин для зміни класу:**
- Зміна формату збереження (з файлу на базу даних)
- Зміна способу відправки повідомлень (з email на SMS)
- Додавання нової валідації
- Зміна формату звіту
- Зміна логіки розрахунку знижок

---

### 2. 🚫 Порушення OCP (Open/Closed Principle)

**Принцип:** *Програмні сутності повинні бути відкриті для розширення, але закриті для модифікації.*

**Порушення в коді:**

#### Приклад 1: Розрахунок знижок

```java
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
```

**Проблеми:**
- ❌ Для додавання нової ролі (наприклад, "vip") потрібно **модифікувати** існуючий метод
- ❌ Використовуються жорстко закодовані умови (`if-else`)
- ❌ Неможливо додати нову стратегію знижок без зміни коду класу
- ❌ Ризик внесення помилок при модифікації

#### Приклад 2: Генерація звітів

```java
public void generateReport() {
    System.out.println("=== ЗВІТ ПРО КОРИСТУВАЧІВ ===");
    for (User user : users) {
        System.out.println("Ім'я: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Роль: " + user.getRole());
        System.out.println("---");
    }
}
```

**Проблеми:**
- ❌ Формат звіту жорстко закодовано (консольний вивід)
- ❌ Для зміни формату (JSON, XML, HTML) потрібно змінювати метод
- ❌ Неможливо додати новий тип звіту без модифікації

---

### 3. 🚫 Порушення DIP (Dependency Inversion Principle)

**Принцип:** *Модулі верхнього рівня не повинні залежати від модулів нижнього рівня. Обидва повинні залежати від абстракцій.*

**Порушення в коді:**

#### Приклад 1: Збереження у файл

```java
private void saveToFile(User user) {
    try {
        FileWriter writer = new FileWriter("users.txt", true);  // Жорстка залежність!
        writer.write(user.getName() + "," + user.getEmail() + "," + user.getRole() + "\n");
        writer.close();
    } catch (IOException e) {
        System.out.println("Помилка запису у файл: " + e.getMessage());
    }
}
```

**Проблеми:**
- ❌ Пряма залежність від `FileWriter` (конкретна реалізація)
- ❌ Неможливо замінити спосіб збереження (база даних, хмара, пам'ять)
- ❌ Складно тестувати (потрібен реальний файл)
- ❌ Жорстко закодовано ім'я файлу

#### Приклад 2: Відправка email

```java
private void sendWelcomeEmail(User user) {
    System.out.println("Відправка email на " + user.getEmail());
    System.out.println("Тема: Ласкаво просимо!");
    System.out.println("Привіт, " + user.getName() + "! Вітаємо в системі.");
}
```

**Проблеми:**
- ❌ Відправка email жорстко закодована в класі
- ❌ Неможливо замінити на інший спосіб сповіщення (SMS, Push)
- ❌ Немає абстракції для сервісу сповіщень
- ❌ Складно тестувати без реальної відправки

#### Приклад 3: Відсутність інверсії залежностей

```java
public void addUser(String name, String email, String role) {
    saveToFile(user);           
    sendWelcomeEmail(user);     
```

**Проблеми:**
- ❌ `UserManager` залежить від конкретних реалізацій, а не від абстракцій
- ❌ Неможливість впровадження залежностей (Dependency Injection)
- ❌ Складно створити mock-об'єкти для тестування

---

## 📊 Додаткові "запахи коду" (Code Smells)

### 1. **God Class (Божественний клас)**
- Клас `UserManager` знає і робить занадто багато

### 2. **Hard-coded values (Жорстко закодовані значення)**
- Ім'я файлу: `"users.txt"`
- Відсотки знижок: `0.2`, `0.15`, `0.05`
- Текст email

### 3. **Long Method**
- Метод `addUser()` робить занадто багато операцій

### 4. **Feature Envy**
- Методи працюють з внутрішніми даними інших класів

---

## ✅ Код "ПІСЛЯ" рефакторингу

### Файл: `src/refactored/java/UserManager.java`

Рефакторений клас використовує **внутрішні інтерфейси та класи** для виправлення порушень SOLID, зберігаючи всю функціональність в одному файлі для простоти.

**Ключові зміни:**

1. **Додано інтерфейси-абстракції** (всередині класу):
   - `Validator` - для валідації даних
   - `UserStorage` - для збереження
   - `NotificationService` - для сповіщень
   - `DiscountStrategy` - для розрахунку знижок
   - `ReportGenerator` - для генерації звітів

2. **Додано конкретні реалізації** (як внутрішні класи):
   - `EmailValidator`, `NameValidator`
   - `FileUserStorage`
   - `EmailNotificationService`
   - `AdminDiscountStrategy`, `PremiumDiscountStrategy`, `RegularDiscountStrategy`, `VipDiscountStrategy`
   - `ConsoleReportGenerator`

3. **Використано Dependency Injection**:
   - Залежності передаються через конструктор
   - Клас працює з абстракціями, а не конкретними реалізаціями

---


**Переваги:**
- ✅ Кожен клас має **одну причину для зміни**
- ✅ Легко тестувати кожен компонент окремо
- ✅ Можна повторно використовувати валідатори в інших місцях
- ✅ Код стає модульним та зрозумілим

---

### 2. ✅ Виправлення OCP (Open/Closed Principle)

**ДО рефакторингу:**
```java
public double calculateDiscount(User user, double amount) {
    String role = user.getRole();
    
    if (role.equals("admin")) {
        return amount * 0.2;
    } else if (role.equals("premium")) {
        return amount * 0.15;
    } else if (role.equals("regular")) {
        return amount * 0.05;
    }
}
```

**ПІСЛЯ рефакторингу:**
```java
public interface DiscountStrategy {
    double calculateDiscount(double amount);
}

public static class AdminDiscountStrategy implements DiscountStrategy {
    public double calculateDiscount(double amount) { return amount * 0.2; }
}

public static class PremiumDiscountStrategy implements DiscountStrategy {
    public double calculateDiscount(double amount) { return amount * 0.15; }
}

private Map<String, DiscountStrategy> discountStrategies;

public double calculateDiscount(User user, double amount) {
    DiscountStrategy strategy = discountStrategies.get(user.getRole());
    return strategy.calculateDiscount(amount);
}

public void addDiscountStrategy(String role, DiscountStrategy strategy) {
    discountStrategies.put(role, strategy);
}
```

**Переваги:**
- ✅ Для додавання нової ролі (VIP) просто створюємо новий клас `VipDiscountStrategy`
- ✅ Не потрібно змінювати існуючий код
- ✅ Відповідає принципу: **відкрито для розширення, закрито для модифікації**

---

### 3. ✅ Виправлення DIP (Dependency Inversion Principle)

**ДО рефакторингу:**
```java
private void saveToFile(User user) {
    FileWriter writer = new FileWriter("users.txt", true);
    writer.write(...);
}

private void sendWelcomeEmail(User user) {
    System.out.println("Відправка email...");
}
```

**ПІСЛЯ рефакторингу:**
```java
public interface UserStorage {
    void save(User user);
}

public interface NotificationService {
    void sendWelcome(User user);
}

public UserManager(Validator emailValidator, 
                   UserStorage storage,  
                   NotificationService notificationService) {  
    this.storage = storage;
    this.notificationService = notificationService;
}

public static class FileUserStorage implements UserStorage {
    public void save(User user) {
    }
}
```

**Переваги:**
- ✅ Легко замінити `FileUserStorage` на `DatabaseUserStorage` або `CloudUserStorage`
- ✅ Легко створити mock-об'єкти для тестування
- ✅ Залежність від абстракцій, а не конкретних реалізацій
- ✅ Можна впроваджувати різні реалізації без зміни `UserManager`

---

### 4. 📊 Порівняння "ДО" та "ПІСЛЯ"

| Критерій | ДО рефакторингу | ПІСЛЯ рефакторингу |
|----------|-----------------|-------------------|
| **Кількість відповідальностей** | 6+ в одному класі | По 1 на клас |
| **Додавання нової ролі** | Потрібна модифікація | Створення нового класу |
| **Зміна способу збереження** | Потрібна модифікація | Створення нової реалізації |
| **Тестування** | Складно (все разом) | Легко (кожен окремо) |
| **Повторне використання** | Неможливо | Можливо |
| **Залежності** | Жорстко закодовані | Впроваджуються ззовні |

---

## 🎯 Висновки

### Що було зроблено:

1. ✅ **Виявлено порушення SOLID**:
   - SRP: клас мав 6+ відповідальностей
   - OCP: неможливість розширення без модифікації
   - DIP: залежність від конкретних реалізацій

2. ✅ **Проведено рефакторинг**:
   - Розділено відповідальності через внутрішні інтерфейси та класи
   - Застосовано Strategy pattern для знижок
   - Використано Dependency Injection

3. ✅ **Результати**:
   - Код легше розуміти та підтримувати
   - Легко додавати нову функціональність
   - Кожен компонент можна тестувати окремо
   - Можна повторно використовувати компоненти

### Навчальні висновки:

- **SRP** забезпечує модульність та простоту підтримки
- **OCP** дозволяє розширювати функціональність без ризику поламати існуючий код
- **DIP** робить код гнучким та легким для тестування


---

## 🚀 Як запустити проект

### Код "ДО" рефакторингу:
```powershell
cd src\main\java
javac UserManager.java Main.java
java main.java.Main
```

### Код "ПІСЛЯ" рефакторингу:
```powershell
cd src\refactored\java
javac UserManager.java Main.java
java refactored.java.Main
```

---

## 📚 Посилання

- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)
- [Refactoring Guru - SOLID](https://refactoring.guru/uk/design-patterns/solid-principles)
- [Clean Code by Robert Martin](https://www.amazon.com/Clean-Code-Handbook-Software-Craftsmanship/dp/0132350882)

---

**Дата останнього оновлення:** 22 листопада 2025
