package com.example.sftp_server.repository;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.ftpserver.ftplet.Authority;
import org.apache.ftpserver.usermanager.impl.ConcurrentLoginPermission;
import org.apache.ftpserver.usermanager.impl.TransferRatePermission;
import org.apache.ftpserver.usermanager.impl.WritePermission;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum UserAuthority {
    WRITE("WRITE", new WritePermission()),
    TRANSFER_RATE("TRANSFER_RATE", new TransferRatePermission(2_000_000_000, 2_000_000_000)),
    CONCURRENT_LOGIN("CONCURRENT_LOGIN", new ConcurrentLoginPermission(2_000_000_000, 2_000_000_000));

    private final String value;
    private final Authority authority;

    public static Authority getAuthorityFromValue(final String value) {

        return Arrays.stream(UserAuthority.values())
                .filter(userAuthority -> userAuthority.getValue().equals(value))
                .map(UserAuthority::getAuthority)
                .findFirst()
                .orElseThrow();
    }

    public static String getValueFromAuthority(final Authority authority) {

        return Arrays.stream(UserAuthority.values())
                .filter(userAuthority -> authority.getClass().isInstance(userAuthority.authority))
                .map(UserAuthority::getValue)
                .findFirst()
                .orElseThrow();
    }
}
