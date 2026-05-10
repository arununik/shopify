package com.auth.controller;

import com.auth.dto.APIResponse;
import com.auth.dto.LoginDto;
import com.auth.dto.UserDto;
import com.auth.entity.User;
import com.auth.repository.UserRepository;
import com.auth.service.AuthService;
import com.auth.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Autowired
    private AuthenticationManager authManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    //http://localhost:8080/api/v1/auth/admin_signup (A url that admin can only acces it)
    @PostMapping("/admin_signup")
    public ResponseEntity<APIResponse<String>> admin(
            @RequestBody UserDto dto

    ){
        APIResponse<String> response=authService.register(dto,"ROLE_ADMIN");
        return new ResponseEntity<>(response, HttpStatus.valueOf(response.getStatus()));

    }

    //http://localhost:8080/api/v1/auth/patient_signup
    @PostMapping("/customer_signup")
    public ResponseEntity<APIResponse<String>> newCustomer(
            @RequestBody UserDto dto

    ){
        APIResponse<String> response=authService.register(dto,"ROLE_CUSTOMER");
        return new ResponseEntity<>(response, HttpStatus.valueOf(response.getStatus()));

    }

    //http://localhost:8080/api/v1/auth/doctor_signup
    @PostMapping("/store_signup")
    public ResponseEntity<APIResponse<String>> newStore(
            @RequestBody UserDto dto

    ){
        APIResponse<String> response=authService.register(dto,"ROLE_STORE");
        return new ResponseEntity<>(response, HttpStatus.valueOf(response.getStatus()));

    }



    @PostMapping("/login")
    public ResponseEntity<APIResponse<String>> loginCheck(@RequestBody LoginDto loginDto){

        APIResponse<String> response = new APIResponse<>();

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

        try {
            Authentication authenticate = authManager.authenticate(token);
            //This line interacts with the DaoAuthenticationProvider and verifies the authentication
            // with username and password which was previously compared in AuthenticationProvider with CustomerUserDetailsService
            //authManager takes the username and password and gives to DaoAuthenticationProvider
            //DaoAuthenticationProvider takes the data and interact with DB using loadUserByUserName gets the actual data
            //from database and then it compares username and password and then it returns to authManager

            if(authenticate.isAuthenticated()) {
                String jwtToken = jwtService.generateToken(loginDto.getUsername(),
                        authenticate.getAuthorities().iterator().next().getAuthority());

                response.setMessage("Login Sucessful");
                response.setStatus(200);
                response.setData(jwtToken);
                return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        response.setMessage("Failed");
        response.setStatus(401);
        response.setData("Un-Authorized Access");
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }

    @GetMapping("/get-user")
    public User getUser(@RequestParam String username) {
        return userRepository.findByUsername(username);
    }

}


