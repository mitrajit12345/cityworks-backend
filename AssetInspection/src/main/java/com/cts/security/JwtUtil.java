package com.cts.security;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	// Make sure this perfectly matches your IAM service!
	private final String SECRET_KEY = "755e4400ca9b850a43dd026081259da308374e93f7e85a5b3d205036c0d9fd4c"; 
	private final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

	public String extractUsername(String token) {
		return extractClaims(token).getSubject();
	}

	public Claims extractClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
	}

	// ✅ CRITICAL FIX: Safely extracts role even if IAM stored it as an array ["ADMIN"]
	public String extractRole(String token) {
		Object roleObj = extractClaims(token).get("role");
		if (roleObj == null) return null;
		
		// If the token stores roles as a list (very common in Spring Security)
		if (roleObj instanceof java.util.List) {
			java.util.List<?> list = (java.util.List<?>) roleObj;
			if (!list.isEmpty()) {
				return list.get(0).toString();
			}
		}
		// If it's just a normal string
		return roleObj.toString();
	}

	public boolean isTokenValid(String token) {
		return !extractClaims(token).getExpiration().before(new Date());
	}
}