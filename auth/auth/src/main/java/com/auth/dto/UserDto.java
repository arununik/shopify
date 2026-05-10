package com.auth.dto;

public class UserDto {
    //When i develop a html form the form details will go to this DTO and
    // then returns to Databse for ex BeanUtils.copyProperties(dto, user);

    private long id;

    private String name;

    private String username;

    private String email;

    private String password;



    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}