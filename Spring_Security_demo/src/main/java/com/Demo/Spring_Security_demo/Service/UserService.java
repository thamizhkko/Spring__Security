package com.Demo.Spring_Security_demo.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestHeader;

import com.Demo.Spring_Security_demo.Model.ERole;
import com.Demo.Spring_Security_demo.Model.MyUsers;
import com.Demo.Spring_Security_demo.Model.Role;
//import com.Demo.Spring_Security_demo.Payload.SignupRequest;
import com.Demo.Spring_Security_demo.Payload.request.LoginRequest;
import com.Demo.Spring_Security_demo.Payload.request.SignupRequest;
import com.Demo.Spring_Security_demo.Payload.response.JwtResponse;
import com.Demo.Spring_Security_demo.Payload.response.MessageResponse;
import com.Demo.Spring_Security_demo.Repository.RoleRepo;
import com.Demo.Spring_Security_demo.Repository.UserRepo;

import jakarta.transaction.Transactional;

@Service
public class UserService {

	@Autowired
	UserRepo repo;
	
	@Autowired
	RoleRepo rolerepo;
	
	@Autowired
	AuthenticationManager authManager;
	
	@Autowired
	JwtService jwtService;
	
	@Autowired
	UserDetailsService userDetailsService;
	
	BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
	
	public ResponseEntity<?> register(SignupRequest user) {
		
		if (repo.existsByUsername(user.getUsername())) {
		      return ResponseEntity
		          .badRequest()
		          .body(new MessageResponse("Error: Username is already taken!"));
		    }

		    if (repo.existsByEmail(user.getEmail())) {
		      return ResponseEntity
		          .badRequest()
		          .body(new MessageResponse("Error: Email is already in use!"));
		    }
		
//		creating new users 
		MyUsers newuser=new MyUsers(user.getUsername()
				, encoder.encode(user.getPassword())
				, user.getEmail());
		
//		 or we can use setter methods
		
		Set<Role> assignedRoles=new HashSet<Role>();
		if(user.getRole()!=null && !user.getRole().isEmpty()) {
			for(String rolename:user.getRole()) {
				ERole roleEnum=ERole.valueOf(rolename.toUpperCase());
				Role role=rolerepo.findByName(roleEnum).orElseThrow(()
						-> new RuntimeException("Error: Role " + roleEnum + " not found."));
				assignedRoles.add(role);
			}
		}else {
			//default role user is provided
			Role userRole=rolerepo.findByName(ERole.ROLE_USER).orElseThrow(()
					->new RuntimeException("Error: Role not found."));
			assignedRoles.add(userRole);
		}
		
		
		newuser.setRoles(assignedRoles);
		 repo.save(newuser);
		 return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}
	
	
	public List<MyUsers> view() {
		return repo.findAll();
	}


	@Transactional
	public ResponseEntity<?> verify(LoginRequest user) {
		Authentication authentication=authManager.authenticate(new UsernamePasswordAuthenticationToken
				(user.getUsername(), user.getPassword()));
	
		 SecurityContextHolder.getContext().setAuthentication(authentication);
		
		 if(authentication.isAuthenticated()) {
			 
			 MyUsers users=repo.findByUsername(user.getUsername());
			 
			List<String> roles= users.getRoles().stream().map(role->role
					 .getName().name()).collect(Collectors.toList());
			 
			String jwt= jwtService.generateToken(user.getUsername());
			
			return ResponseEntity.ok(new JwtResponse(jwt
					, users.getId()
					, users.getUsername(),
					users.getEmail(), roles));
		}
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new MessageResponse("error not found!!!"));
				
	
	}
	
	
	public ResponseEntity<?> validateTokens(String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Missing or invalid Authorization header");
            }

            String token = authHeader.substring(7); // Remove "Bearer "

            String username = jwtService.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            boolean isValid = jwtService.validateToken(token, userDetails);
            if (!isValid) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            // Optional: Return user info or roles
            Map<String, Object> response = new HashMap();
            response.put("username", userDetails.getUsername());
            response.put("roles", userDetails.getAuthorities());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token validation failed: " + e.getMessage());
        }
    }
	
}
