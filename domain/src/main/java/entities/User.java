package entities;

import lombok.Data;

import java.util.UUID;
@Data
public class User {
    private String id = UUID.randomUUID().toString();
    private String firstName;
    private String lastName;
    private String email;

    public User(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    public User(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = firstName + lastName + "@gmail.com";

    }

    protected void sayName(String id) {
        System.out.println("This is a User" + firstName);
    }
}
