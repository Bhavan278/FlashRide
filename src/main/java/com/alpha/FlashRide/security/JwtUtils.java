package com.alpha.FlashRide.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtils {

	private static final Logger log = LoggerFactory.getLogger(JwtUtils.class);

	@Value("${jwt.secret:}")
	private String secretKeyString;

	@Value("${jwt.expiration-ms:86400000}")
	private long expirationMs;

	private final Environment environment;
	private SecretKey secretKey;

	public JwtUtils(Environment environment) {
		this.environment = environment;
	}

	@PostConstruct
	public void init() {
		byte[] keyBytes;
		if (secretKeyString == null || secretKeyString.isBlank()) {
			boolean isProd = Arrays.asList(environment.getActiveProfiles()).contains("prod");
			if (isProd) {
				throw new IllegalStateException("JWT_SECRET must be configured with at least 32 characters in production.");
			}
			keyBytes = new byte[48];
			new SecureRandom().nextBytes(keyBytes);
			log.warn("JWT_SECRET not set; generated an ephemeral signing key for this session. Set JWT_SECRET in production.");
		} else {
			keyBytes = secretKeyString.getBytes(StandardCharsets.UTF_8);
			if (keyBytes.length < 32) {
				throw new IllegalStateException("JWT_SECRET must be at least 32 bytes long for HS256.");
			}
		}
		this.secretKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public long getExpirationMs() {
		return expirationMs;
	}

	public String generateToken(String username, String role) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.subject(username)
				.claim("role", role)
				.issuedAt(new Date(now))
				.expiration(new Date(now + expirationMs))
				.signWith(secretKey)
				.compact();
	}

	public Claims parseAndValidate(String token) {
		Claims claims = Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
		if (claims.getExpiration() != null && claims.getExpiration().before(new Date())) {
			throw new IllegalArgumentException("JWT token expired");
		}
		return claims;
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public String extractRole(String token) {
		Object r = parseAndValidate(token).get("role");
		return r == null ? null : r.toString();
	}

	public Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		return claimsResolver.apply(parseAndValidate(token));
	}

	public boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	public boolean isTokenValid(String token, String username) {
		final String extractedUsername = extractUsername(token);
		return extractedUsername != null && extractedUsername.equals(username) && !isTokenExpired(token);
	}
}
