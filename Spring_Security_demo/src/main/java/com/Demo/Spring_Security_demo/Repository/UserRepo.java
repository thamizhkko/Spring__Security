package com.Demo.Spring_Security_demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Demo.Spring_Security_demo.Model.MyUsers;

public interface UserRepo extends JpaRepository<MyUsers, Integer> {

	MyUsers findByUsername(String username);
	
	Boolean existsByUsername(String username);

	  Boolean existsByEmail(String email);
}
