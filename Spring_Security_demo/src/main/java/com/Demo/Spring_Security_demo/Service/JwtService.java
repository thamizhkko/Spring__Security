package com.Demo.Spring_Security_demo.Service;

import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${bezdoker.app.jwtSecret}")
	String secretKeys;
	
	/*	
	we can use this key genereator for generating 256bits - secretkey
	
	 * public JwtService() { try { KeyGenerator
	 * keygen=KeyGenerator.getInstance("HmacSHA256"); SecretKey
	 * sk=keygen.generateKey();
	 * secretKeys=Base64.getEncoder().encodeToString(sk.getEncoded()); } catch
	 * (NoSuchAlgorithmException e) { e.printStackTrace(); } }
	 */
	
	public String generateToken(String username) {

		Map<String, Object> claims = new HashMap<String, Object>();

		return Jwts.builder()
				.claims()
				.add(claims)
				.subject(username)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + 60 * 60 * 30))
				.and()
				.signWith(getkey())
				.compact();

	}

	private SecretKey getkey() {
		
		return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKeys));
	}

	public String extractUsername(String token) {

		return extractClaim(token,Claims::getSubject);
		
		 
	}

	private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
	final Claims claims=extractAllClaims(token);
		return claimResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return  Jwts.parser()
				.verifyWith(getkey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	public boolean validateToken(String token, UserDetails myDetails) {

		String userName=extractUsername(token);
		
		return userName.equals(myDetails.getUsername())&& !istokenExpired(token);
		
		
		
//		Jwts.parser().verifyWith(getkey()).build().parseSignedClaims(token);
		
		
	}

	private boolean istokenExpired(String token) {
		// TODO Auto-generated method stub
		return extractExpiration(token).before(new Date());
	}

	private Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}
}
