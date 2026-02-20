package com.drivz.authservice.helpers;

import com.drivz.commonLibrary.models.Passenger;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * 
 * */
public class AuthPassenger extends Passenger implements UserDetails {
    
    private String username;
    private String password;
    
    public AuthPassenger(Passenger passenger){
        this.username = passenger.getEmail();
        this.password = passenger.getPassword();
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getUsername() {
        return this.username;
    }
    @Override
    public String getPassword(){
        return this.password;
    }
}
