package com.example.bookshelf.service.database;

import com.example.bookshelf.model.entities.UserEntity;
import com.example.bookshelf.model.form.UserForm;
import com.example.bookshelf.repository.UserRepository;
import com.example.bookshelf.service.rest.verification.EmailVerification;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserDatabaseService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository repository;
    private final EmailVerification emailVerification;

    public void registerNewAccount(UserForm userForm) {
        UserEntity userEntity = UserEntity.builder()
                .username(userForm.getUsername())
                .password(passwordEncoder.encode(userForm.getPassword()))
                .email(userForm.getEmail())
                .build();

        repository.save(userEntity);
        emailVerification.sendVerificationEmail(userEntity);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Not found"));
    }
}
