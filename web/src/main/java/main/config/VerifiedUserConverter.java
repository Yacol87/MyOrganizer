package main.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.ArrayList;
import java.util.List;

public class VerifiedUserConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final List<String> userEmails;

    public VerifiedUserConverter(List<String> userEmails) {
        this.userEmails = userEmails;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt token){
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (isValidatedUser(token)){
            authorities.add(new SimpleGrantedAuthority("USER"));
        }
        return new JwtAuthenticationToken(token, authorities);
    }

    private boolean isValidatedUser(Jwt token){
        String email = token.getClaimAsString("email");
        boolean verified = Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified"));
        if (email == null || !verified){
            return false;
        }
        for (String userEmail : userEmails){
            if (userEmail.trim().equalsIgnoreCase(email)){
                return true;
            }
        }
        return false;
    }
}
