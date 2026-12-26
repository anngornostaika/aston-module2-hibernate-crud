package org.example;

import config.HibernateUtil;
import dao.HibernateUserDao;
import dao.UserDao;
import service.UserService;
import ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        try {
            UserDao userDao = new HibernateUserDao(HibernateUtil.getSessionFactory());
            UserService userService = new UserService(userDao);
            new ConsoleMenu(userService).run();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}