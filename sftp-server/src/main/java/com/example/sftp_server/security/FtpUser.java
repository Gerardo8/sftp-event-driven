package com.example.sftp_server.security;

import com.example.sftp_server.repository.UserAuthority;
import com.example.sftp_server.repository.UserEntity;
import org.apache.ftpserver.ftplet.Authority;
import org.apache.ftpserver.ftplet.AuthorizationRequest;
import org.apache.ftpserver.ftplet.User;

import java.io.File;
import java.util.List;
import java.util.Objects;

public class FtpUser implements User {

    private final String username;
    private final String password;
    private final Boolean enabled;
    private final List<Authority> authorities;
    private final File homeDirectory;

    public FtpUser(final UserEntity userEntity, final File homeDirectory) {
        this.username = userEntity.username();
        this.password = userEntity.password();
        this.enabled = userEntity.enabled();
        this.homeDirectory = homeDirectory;
        this.authorities = this.createAuthoritiesFrom(userEntity.authorities());
    }

    @Override
    public String getName() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public List<? extends Authority> getAuthorities() {

        return this.authorities;
    }

    @Override
    public List<? extends Authority> getAuthorities(Class<? extends Authority> aClass) {

        return this.getAuthorities()
                .stream()
                .filter(authority -> authority.getClass().equals(aClass))
                .toList();
    }

    @Override
    public AuthorizationRequest authorize(AuthorizationRequest authorizationRequest) {

        return this.getAuthorities()
                .stream()
                .filter(authority -> authority.canAuthorize(authorizationRequest))
                .map(authority -> authority.authorize(authorizationRequest))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow();
    }

    @Override
    public int getMaxIdleTime() {
        return 60_000;
    }

    @Override
    public boolean getEnabled() {
        return this.enabled;
    }

    @Override
    public String getHomeDirectory() {
        return this.homeDirectory.getAbsolutePath();
    }

    private List<Authority> createAuthoritiesFrom(List<String> userAuthorities) {

        return userAuthorities
                .stream()
                .map(UserAuthority::getAuthorityFromValue).toList();
    }
}
