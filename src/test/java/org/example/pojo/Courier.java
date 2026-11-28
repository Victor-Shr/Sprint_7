package org.example.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data // эта аннотация заменяет геттеры и сеттеры в коде. Они работают, но находятся под капотом
@AllArgsConstructor // эта аннотация генерирует конструктор со всеми полями класса, он так же существует под капотом
public class Courier {
    private String login;
    private String password;
    private String firstName;
}
