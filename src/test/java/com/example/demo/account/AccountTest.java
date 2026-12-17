package com.example.demo.account;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AccountTest {

    private Account target;

    @BeforeEach
    void setUp() {
        target = new Account();

    }

    @Test
    void shouldReturnFalseIsLocked_1() {
        target.setLockout(0);

        boolean actual = target.isLocked();
        assertThat(actual).isEqualTo(false);
    }

    @Test
    void shouldReturnFalseIsLocked_2() {
        target.setLockout(1);
        target.setLockedAt(LocalDateTime.now().minus(Duration.ofMinutes(60)));

        boolean actual = target.isLocked();
        assertThat(actual).isEqualTo(false);
    }

    @Test
    void shouldReturnTrueIsLocked_1() {
        target.setLockout(1);
        target.setLockedAt(LocalDateTime.now());

        boolean actual = target.isLocked();
        assertThat(actual).isEqualTo(true);
    }

    @Test
    void shouldReturnTrueIsLocked_2() {
        target.setLockout(1);

        boolean actual = target.isLocked();
        assertThat(actual).isEqualTo(true);
    }

}
