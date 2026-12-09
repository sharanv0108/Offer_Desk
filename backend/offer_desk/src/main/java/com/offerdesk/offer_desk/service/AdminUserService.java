package com.offerdesk.offer_desk.service;

import com.offerdesk.offer_desk.admin.AdminUser;
import com.offerdesk.offer_desk.repository.AdminUserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final AdminUserRepository adminUserRepository;

    @Transactional(readOnly = true)
    public Optional<AdminUser> findByUsername(String username) {
        return adminUserRepository.findByUsernameIgnoreCase(username);
    }
}
