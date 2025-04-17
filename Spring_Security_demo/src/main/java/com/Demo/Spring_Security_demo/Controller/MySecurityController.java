package com.Demo.Spring_Security_demo.Controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Demo.Spring_Security_demo.Model.MyUsers;
import com.Demo.Spring_Security_demo.Payload.request.LoginRequest;
import com.Demo.Spring_Security_demo.Payload.request.SignupRequest;
import com.Demo.Spring_Security_demo.Payload.response.JwtResponse;
import com.Demo.Spring_Security_demo.Service.JwtService;
import com.Demo.Spring_Security_demo.Service.UserService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class MySecurityController {

	@Autowired
	UserService service;
	
	@Autowired
	JwtService jwtService;
	
	@Autowired
	UserDetailsService userDetailsService;
	
	@GetMapping("/")
	public String  greet(HttpServletRequest http) {
		
		http.getSession().getId();
		
		return "hello world  "+http.getSession().getId();
	}
	
	@PostMapping("/signup")
	public ResponseEntity<?> addUsers(@RequestBody SignupRequest user) {
		
		return service.register(user);	
	}
	
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest user) {
		return service.verify(user);
	}
	
	@GetMapping("/view")
	public List<MyUsers> getAllUsers(){
		return service.view();
	}
	
	@GetMapping("/validate")
    public ResponseEntity<?> validatingTokens(@RequestHeader("Authorization") String authHeader) {
        
		return service.validateTokens(authHeader);
    }

	
}
