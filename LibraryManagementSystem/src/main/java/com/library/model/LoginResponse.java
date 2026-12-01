
package com.library.model;

public class LoginResponse {

    private int id;
    private String name;
    private String email;
    private String role;
    private int memberId;

    public LoginResponse() {
    }

    public LoginResponse(int id, String name, String email,
                         String role, int memberId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.memberId = memberId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }
}
