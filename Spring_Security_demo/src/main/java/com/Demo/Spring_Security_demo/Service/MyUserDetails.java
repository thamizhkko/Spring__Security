package com.Demo.Spring_Security_demo.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.Demo.Spring_Security_demo.Model.MyUsers;
import com.Demo.Spring_Security_demo.Repository.UserRepo;

import jakarta.transaction.Transactional;

@Service
public class MyUserDetails implements UserDetailsService{

	@Autowired
	UserRepo repo;
	
	
	@Override
	@Transactional
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		MyUsers user=repo.findByUsername(username);
				
		if(user==null) {
			System.out.println("not found user");
		}
		
		return new UserPrincipal(user) ;
	}

}
