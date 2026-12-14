package org.sebsy.bestioles.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    private Integer age;

    @Column(nullable = false, length = 50, unique = true)
    private String login;

    @Column(name = "mdp", nullable = false, length = 100)
    private String password;

    @Column(nullable = false)
    private boolean active = true;

    protected Person() {
    }

    public Person(String firstname, String lastname, Integer age, String login, String password) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.age = age;
        this.login = login;
        this.password = password;
    }

    public Integer getId() {
        return id;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public Integer getAge() {
        return age;
    }

    public String getLogin() {
        return login;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public String toString() {
        return "Person{id=" + id + ", firstname='" + firstname + "', lastname='" + lastname + "'}";
    }
}
