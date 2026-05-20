package com.carrental.server.security;

import com.carrental.core.domain.User;
import com.carrental.core.ports.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Bridges Spring Security to our domain User entity.
 * Roles are exposed as Spring authorities prefixed with "ROLE_".
 */
@Service
public class CarFleetUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CarFleetUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        return new org.springframework.security.core.userdetails.User(
                u.getUsername(),
                u.getPasswordHash(),
                Boolean.TRUE.equals(u.getActive()),  // enabled
                true, true, true,                    // accountNonExpired/credentialsNonExpired/accountNonLocked
                List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))
        );
    }
}
