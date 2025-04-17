package com.Demo.Spring_Security_demo.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.Demo.Spring_Security_demo.Model.MyUsers;

public class UserPrincipal implements UserDetails{

	private static final long serialVersionUID = 1L;

	
	private MyUsers user;
	
	public UserPrincipal(MyUsers user) {
		this.user = user;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
//		Collections.singletonList(new SimpleGrantedAuthority("USER"));
		return user.getRoles().stream()
				.map(role->new SimpleGrantedAuthority(role.getName().name()))
				.collect(Collectors.toList());
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() {
		return user.getUsername();
	}

}
