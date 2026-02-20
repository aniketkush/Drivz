package com.drivz.authservice.services;

import com.drivz.authservice.helpers.AuthPassenger;
import com.drivz.authservice.repository.PassengerRepository;
import com.drivz.commonLibrary.models.Passenger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;
/* this is responsible for loading user in the form of UserDetails object for Auth   */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private PassengerRepository passengerRepository;
    
 
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
     
        Optional<Passenger> passenger = this.passengerRepository.findByEmail(email);
       
        if(passenger.isPresent()){
            return new AuthPassenger(passenger.get());
        }
        else{
            System.out.println("throwing error");
            throw new UsernameNotFoundException("can not find the passenger by the given email");
        }
    }
}
