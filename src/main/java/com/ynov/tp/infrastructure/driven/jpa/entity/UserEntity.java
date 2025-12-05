package com.ynov.tp.infrastructure.driven.jpa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @Column(length = 26)
    private String id;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(nullable = false)
    private String password;

    @Column(name = "client_id", length = 26, nullable = false)
    private String clientId;

    public UserEntity() {
    }

    public UserEntity(String id, String login, String password, String clientId) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.clientId = clientId;
    }

    public String getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getClientId() {
        return clientId;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }
}
