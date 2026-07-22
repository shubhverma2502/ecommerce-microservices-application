package com.ecommerce.authservice.controller;

import com.ecommerce.authservice.entity.Role;
import com.ecommerce.authservice.entity.User;
import com.ecommerce.authservice.enums.ERole;
import com.ecommerce.authservice.exception.InvalidCredentialsException;
import com.ecommerce.authservice.exception.UserAlreadyExistsException;
import com.ecommerce.authservice.jwt.JwtUtils;
import com.ecommerce.authservice.payload.LoginRequestPayload;
import com.ecommerce.authservice.payload.LoginResponsePayload;
import com.ecommerce.authservice.payload.SignUpRequestPayload;
import com.ecommerce.authservice.repository.RoleRepository;
import com.ecommerce.authservice.repository.UserRepository;
import com.ecommerce.authservice.service.UserDetailsImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtUtils jwtUtils;

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private Optional<User> getOptionalUser(String email) {
        return userRepository.findByEmail(email);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignUpRequestPayload signUpRequest) {

        var username = getOptionalUser(signUpRequest.getEmail());
        if (username.isPresent()) {
            LOGGER.debug("An account with email {} already exists.", signUpRequest.getEmail());
            throw new UserAlreadyExistsException("User with given email already exists");
//            return new ResponseEntity<>("User with given email already exists", HttpStatus.BAD_REQUEST);
        }
        if (userRepository.existsByMobileNumber(signUpRequest.getMobileNumber())) {
            return ResponseEntity.badRequest().body("Mobile number already exists");
        }
        if (!signUpRequest.isPasswordAndConfirmPasswordMatches()) {
            return ResponseEntity.badRequest().body("Password and Confirm Password do not match");
        }

        User user = new User();
        user.setEmail(signUpRequest.getEmail());
        user.setFirstname(signUpRequest.getFirstname());
        user.setLastname(signUpRequest.getLastname());
        user.setMobileNumber(signUpRequest.getMobileNumber());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));

        Role customerRole = roleRepository.findByName(ERole.ROLE_CUSTOMER)
                .orElseThrow(() -> new RuntimeException("Customer role not found"));

        user.setRoles(Set.of(customerRole));
        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully!");
    }

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequestPayload loginRequest){
            try{
                Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));
                SecurityContextHolder.getContext().setAuthentication(authentication);
                String jwt = jwtUtils.generateJwtToken(authentication);
                UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
                List<String> roles = userDetails.getAuthorities().stream()
                        .map(item -> item.getAuthority())
                        .collect(Collectors.toList());

                LoginResponsePayload response = new LoginResponsePayload();

                response.setToken(jwt);
                response.setId(userDetails.getId());
                response.setEmail(userDetails.getEmail());
                response.setFirstname(userDetails.getFirstname());
                response.setLastname(userDetails.getLastname());
                response.setRoles(roles);

                return ResponseEntity.ok(response);

            }catch (AuthenticationException e) {
                LOGGER.error("Authentication failed ", e);
                throw new InvalidCredentialsException("Invalid email or password.");
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password.");
            }
    }


}
