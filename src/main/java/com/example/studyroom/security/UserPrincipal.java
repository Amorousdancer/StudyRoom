package com.example.studyroom.security;

import java.io.Serializable;

public class UserPrincipal implements Serializable {

    private Long id;
    private String username;
    private String userType;

    public UserPrincipal() {
    }

    public UserPrincipal(Long id, String username, String userType) {
        this.id = id;
        this.username = username;
        this.userType = userType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }
}
