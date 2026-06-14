/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.final_poe_part3;

/**
 *
 * @author Student
 */

 

import java.util.List;

public class Login {
    
    private List<Final_Poe_Part3.User> users;

    public Login(List<Final_Poe_Part3.User> users) {
        this.users = users;
    }

    public boolean loginUser(String username, String password) {
        if (username == null || password == null || users == null) {
            return false;
        }
        
        for (Final_Poe_Part3.User user : users) {
            if (username.equals(user.getUsername()) && 
                password.equals(user.getPassword())) {
                return true;
            }
        }
        return false;
    }

    public String returnLoginStatus(boolean status, String username) {
        if (status) {
            return "✓ Login successful! Welcome back, " + username + "!";
        } else {
            return "✗ Login failed: Invalid username or password.";
        }
    }
}
    

