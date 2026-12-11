package com.example.bookshelf.service.rest.verification;

import com.example.bookshelf.exception.VerificationException;
import com.example.bookshelf.model.entities.UserEntity;
import com.example.bookshelf.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;

import io.jsonwebtoken.security.Keys;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailVerification {

    private final SecretKey key;
    private final JavaMailSender mailSender;
    private final String baseUrl;
    private final UserRepository userRepository;

    // retrieve secret key for future signatures
    public EmailVerification(@Value("${email_verification_base_url}") String baseUrl, @Value("${jjwt_key}") String secretKey, JavaMailSender mailSender, UserRepository userRepository) {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.baseUrl = baseUrl;
        this.mailSender = mailSender;
        this.userRepository = userRepository;
    }


    // Create a JWT verification token that last for ten minutes
    public String createVerificationToken(String userId, String userEmail) {

        Instant now = Instant.now();

        return Jwts.builder()
                .subject(userId) // provide user ID
                .claim("userEmail", userEmail) // claim metadata for user email
                .claim("purpose", "email_verification") // claim metadata for purpose of sending this token
                .issuedAt(Date.from(now)) // create a trust window
                .expiration(Date.from(now.plus(Duration.ofMinutes(5)))) // define duration of the token //TODO change duration
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }


    public void sendVerificationEmail(UserEntity user) {

        String token = createVerificationToken(String.valueOf(user.getUserId()), user.getEmail());
        String verifyUrl = baseUrl + "verify?token=" +
                URLEncoder.encode(token, StandardCharsets.UTF_8); //should token be visible? (jwt.io decompiler)

        String message = "Hello, " + user.getUsername() + ".\nPlease verify your email:\n" + verifyUrl; //TODO test message body (?)

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("noreply@bookshelf.local");
        mail.setTo(user.getEmail());
        mail.setSubject("Email Verification");
        mail.setText(message);
        mailSender.send(mail);
    }

    public String handleVerification(String token) {

        Claims claims;

        try {

            claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException e) {
            throw new VerificationException("Link has expired.");
        } catch (JwtException e) {
            throw new VerificationException("Invalid token.");
        }

        String purpose = claims.get("purpose", String.class);

        if (!"email_verification".equals(purpose)) {
            throw new VerificationException("Invalid purpose");
        }

        String userId = claims.getSubject();
        UserEntity user = userRepository.findById(Integer.valueOf(userId)).orElseThrow(
                () -> new VerificationException("User not found")
        );

        String userEmail = claims.get("userEmail", String.class);

        if (!user.getEmail().equals(userEmail)) {
            throw new VerificationException("Invalid user email");
        }

        if (user.isVerified()) {
            return "Email already verified";
        }

        user.setVerified(true);
        userRepository.save(user);

        return "Email verified";
    }
}