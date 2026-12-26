package ui;

import exception.DataAccessException;
import exception.DuplicateEmailException;
import exception.UserNotFoundException;
import model.User;
import service.UserService;
import validation.UserValidator;

import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final UserService userService;
    private final Scanner scanner;

    public ConsoleMenu(UserService userService) {
        this.userService = userService;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> createUser();
                    case "2" -> findById();
                    case "3" -> listUsers();
                    case "4" -> updateUser();
                    case "5" -> deleteUser();
                    case "0" -> {
                        System.out.println("Выход...");
                        return;
                    }
                    default -> System.out.println("Неизвестная команда, попробуйте снова");
                }
            } catch (IllegalArgumentException | DuplicateEmailException | UserNotFoundException ex) {
                System.out.println("Ошибка: " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("Ошибка базы данных: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Непредвиденная ошибка: " + ex.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("""
                
                 User Service
                1. Создать пользователя
                2. Найти пользователя по ID
                3. Показать всех пользователей
                4. Обновить пользователя
                5. Удалить пользователя
                0. Выход 
                Выберите пункт:""");
    }


    private void createUser() {
        String name = promptName("Имя: ");
        String email = promptEmail("Email:");
        Integer age = promptAge("Возраст:");

        User created = userService.createUser(name, email, age);
        System.out.println("Создан: " + created);
    }

    private void findById() {
        Long id = promptId("id:");

        User user = userService.getById(id);
        System.out.println(user);

    }

    private void listUsers() {
        List<User> users = userService.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("Пользователей пока нет");
            return;
        }
        users.forEach(System.out::println);
    }

    private void updateUser() {
        Long id = promptId("id пользователя для обновления: ");
        userService.ensureExists(id); // проверяем ID до ввода остальных полей

        String name = promptName("Новое имя:");
        String email = promptEmail("Новый email:");
        Integer age = promptAge("Новый возраст:");

        User updated = userService.updateUser(id, name, email, age);
        System.out.println("Обновлён: " + updated);
    }

    private void deleteUser() {
        Long id = promptId("id пользователя для удаления: ");
        boolean deleted = userService.deleteUser(id);
        System.out.println(deleted ? "Удалён." : "Пользователь с таким id не найден.");
    }

    private String promptName(String label) {
        while (true) {
            System.out.println(label);
            String input = scanner.nextLine();
            try {
                UserValidator.validateName(input);
                return UserValidator.normalizeName(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private String promptEmail(String label) {
        while (true) {
            System.out.println(label);
            String input = scanner.nextLine();
            try {
                UserValidator.validateEmail(input);
                return UserValidator.normalizeEmail(input);
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private Integer promptAge(String label) {
        while (true) {
            System.out.println(label);
            String input = scanner.nextLine().trim();
            try {
                int age = Integer.parseInt(input);
                UserValidator.validateAge(age);
                return age;
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private Long promptId(String label) {
        while (true) {
            System.out.println(label);
            String input = scanner.nextLine().trim();
            try {
                long id = Long.parseLong(input);
                if (id <= 0) {
                    System.out.println("Ошибка: id должен быть положительным числом");
                    continue;
                }
                return id;
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число");
            }
        }
    }
}
