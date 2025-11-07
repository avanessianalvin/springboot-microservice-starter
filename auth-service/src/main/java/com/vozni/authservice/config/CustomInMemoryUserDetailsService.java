package com.vozni.authservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;


/**
 * use this one for testing or not to implement db user
 */

//@Configuration
public class CustomInMemoryUserDetailsService {

    //@Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.withUsername("admin")
                //password is 1234
                .password("$2a$12$E2vOpsHiePd35/wzA/bBOei6Zgfe.JM26xdk.wvWyo9YiLyn4T20e")
                .roles("ADMIN")
                .build();

        UserDetails user = User.withUsername("user")
                .password("$2a$12$E2vOpsHiePd35/wzA/bBOei6Zgfe.JM26xdk.wvWyo9YiLyn4T20e")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }


}

