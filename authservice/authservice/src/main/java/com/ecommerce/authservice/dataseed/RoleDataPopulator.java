package com.ecommerce.authservice.dataseed;

import com.ecommerce.authservice.entity.Role;
import com.ecommerce.authservice.enums.ERole;
import com.ecommerce.authservice.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
@Order(1)
public class RoleDataPopulator implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        for (ERole roleName : ERole.values()) {

            if (roleRepository.findByName(roleName).isEmpty()) {

                Role role = new Role();
                role.setName(roleName);

                roleRepository.save(role);
            }
        }
    }
}
