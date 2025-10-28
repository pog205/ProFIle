package org.example.profile.security;

import jakarta.transaction.Transactional;
import org.example.profile.entity.User;
import org.example.profile.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> user = userRepository.findUserByUsername(username); // hoặc findByUsername

        if (user.isEmpty()) {
            throw new UsernameNotFoundException("User Not Found: " + username);
        }

        User foundUser = user.get();
        return UserDetailsImpl.builder()
                .id(foundUser.getId().longValue())
                .username(foundUser.getUsername())
                .email(foundUser.getEmail())
                .password(foundUser.getPassword())
                .authorities(Collections.singletonList(
                        new SimpleGrantedAuthority(foundUser.getRole().getName().name())))
                .build();
    }
}
