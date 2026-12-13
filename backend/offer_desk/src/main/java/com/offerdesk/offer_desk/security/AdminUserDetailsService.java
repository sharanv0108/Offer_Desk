package com.offerdesk.offer_desk.security;

import com.offerdesk.offer_desk.admin.domain.AdminUser;
import com.offerdesk.offer_desk.admin.repository.AdminUserRepository;
import com.offerdesk.offer_desk.students.domain.StudentUser;
import com.offerdesk.offer_desk.students.repository.StudentUserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Loads either account type for the shared authentication and JWT pipeline.
@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;
    private final StudentUserRepository studentUserRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<AdminUser> admin = adminUserRepository.findByUsernameIgnoreCase(username);
        Optional<StudentUser> student = studentUserRepository.findByUsernameIgnoreCase(username);

        if (admin.isPresent() == student.isPresent()) {
            throw new UsernameNotFoundException("Account not found");
        }

        return admin
                .map(
                        account ->
                                User.withUsername(account.getUsername())
                                        .password(account.getPassword())
                                        .roles(account.getRole().name())
                                        .build())
                .orElseGet(
                        () -> {
                            StudentUser account = student.orElseThrow();
                            return User.withUsername(account.getUsername())
                                    .password(account.getPassword())
                                    .roles("STUDENT")
                                    .build();
                        });
    }
}
