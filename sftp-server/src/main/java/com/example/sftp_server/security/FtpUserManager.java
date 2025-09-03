package com.example.sftp_server.security;

import com.example.sftp_server.repository.UserAuthority;
import com.example.sftp_server.repository.UserEntity;
import com.example.sftp_server.repository.UserEntityRepository;
import org.apache.ftpserver.ftplet.Authentication;
import org.apache.ftpserver.ftplet.AuthenticationFailedException;
import org.apache.ftpserver.ftplet.User;
import org.apache.ftpserver.ftplet.UserManager;
import org.apache.ftpserver.usermanager.UsernamePasswordAuthentication;
import org.apache.ftpserver.usermanager.impl.WritePermission;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.Assert;

import java.io.File;
import java.util.List;
import java.util.Optional;

public class FtpUserManager implements UserManager {

    private final File root;
    private final UserEntityRepository userEntityRepository;
    private final PasswordEncoder passwordEncoder;

    public FtpUserManager(File root, UserEntityRepository userEntityRepository) {
        this.root = root;
        this.userEntityRepository = userEntityRepository;
        this.passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Override
    public User getUserByName(String username) {

        return this.userEntityRepository.findById(username)
                .map(this::ftpUserWithHomeDirectory)
                .orElseThrow();
    }

    @Override
    public String[] getAllUserNames() {

        return this.userEntityRepository.findAll()
                .stream()
                .map(UserEntity::username)
                .toArray(String[]::new);
    }

    @Override
    public void delete(String username) {
        this.userEntityRepository.deleteById(username);
    }

    @Override
    public void save(User user) {

        final List<String> authorities = user.getAuthorities().stream()
                .map(UserAuthority::getValueFromAuthority).toList();

        final var encoded = this.passwordEncoder.encode(user.getPassword());

        final var entity = UserEntity.builder()
                .username(user.getName())
                .password(encoded)
                .enabled(user.getEnabled())
                .authorities(authorities)
                .build();

        this.userEntityRepository.save(entity);
    }

    @Override
    public boolean doesExist(String username) {

        return this.userEntityRepository.existsById(username);
    }

    @Override
    public User authenticate(Authentication authentication) throws AuthenticationFailedException {

        final var upa = (UsernamePasswordAuthentication) authentication;
        final var username = upa.getUsername();

        return Optional.of(this.getUserByName(username))
                .filter(user -> this.passwordEncoder.matches(upa.getPassword(), user.getPassword()))
                .orElseThrow(() -> new AuthenticationFailedException("Authentication has failed! Try your username and password."));

    }

    @Override
    public String getAdminName() {
        return "admin";
    }

    @Override
    public boolean isAdmin(String username) {

        return !this.getUserByName(username)
                .getAuthorities(WritePermission.class)
                .isEmpty();
    }

    private User ftpUserWithHomeDirectory(final UserEntity userEntity) {
        final File home = new File(new File(root, userEntity.username()), "home");
        Assert.isTrue(home.exists() || home.mkdirs(), "the home directory " + home.getAbsolutePath() + " must exist");
        return new FtpUser(userEntity, home);
    }

}
