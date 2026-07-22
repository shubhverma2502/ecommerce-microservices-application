package com.ecommerce.authservice.dataseed;

import com.ecommerce.authservice.entity.User;
import com.ecommerce.authservice.enums.ERole;
import com.ecommerce.authservice.repository.RoleRepository;
import com.ecommerce.authservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@Order(2)
public class SuperUserDataPopulator implements CommandLineRunner {

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (!userRepository.existsByEmail("admin@ecommerce.com")) {

            User user = new User();

            user.setEmail("admin@ecommerce.com");
            user.setPassword(passwordEncoder.encode("Admin@1234"));
            user.setFirstname("Super");
            user.setLastname("Administrator");
            user.setMobileNumber("9511841145");

            roleRepository.findByName(ERole.ROLE_ADMIN)
                    .ifPresent(role -> user.setRoles(Set.of(role)));

            userRepository.save(user);
        }
    }
}
