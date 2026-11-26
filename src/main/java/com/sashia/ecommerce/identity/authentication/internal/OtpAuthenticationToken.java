package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

class OtpAuthenticationToken extends AbstractAuthenticationToken {

    private final Object principal;
    private final LoginType channel;
    private String code;

    OtpAuthenticationToken(String identifier, String code, LoginType channel) {
        super((Collection<? extends GrantedAuthority>) null);
        this.principal = identifier;
        this.code = code;
        this.channel = channel;
        setAuthenticated(false);
    }

    OtpAuthenticationToken(UserDetails principal, Collection<? extends GrantedAuthority> authorities, LoginType channel) {
        super(authorities);
        this.principal = principal;
        this.code = null;
        this.channel = channel;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return code;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    LoginType getChannel() {
        return channel;
    }

    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
        this.code = null;
    }

}
