package com.marketplace.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class Users {

    @Id
    @Column(name = "user_id")
    private Integer user_id;

    @Column(name = "email")
    private String email;

    @Column(name = "name")
    private String name;

    @Column(name = "phone_number")
    private String phone_number;

    @Column(name = "created_at")
    private java.sql.Timestamp created_at;

    @Column(name = "updated_at")
    private java.sql.Timestamp updated_at;

    //generate getters and setters of all the above fields
    // generate constructor with all the above fields
    public Users() {
    }

    public Users(Integer user_id, String email, String name, String phone_number) {
        this.user_id = user_id;
        this.email = email;
        this.name = name;
        this.phone_number = phone_number;

    }

    // create getters and setters for all the above fields

    public Integer getUser_id() {
        return user_id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

     public void setEmail(String email) {
        this.email = email;
    }

     public java.sql.Timestamp getCreated_at() {
        return created_at;
    }

}