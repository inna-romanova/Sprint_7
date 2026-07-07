package org.example.model;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class Courier {
    private String login;
    private String password;
    private String firstName;

    // Конструктор со всеми параметрами
    public Courier(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }

    // Ручные геттеры, которые IntelliJ IDEA гарантированно увидит без Lombok
    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }

    // Ручные сеттеры на случай использования в других тестах
    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
}