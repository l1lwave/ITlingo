package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.itlingo.auth.model.User;
import com.itlingo.auth.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UserDetailsServiceImplTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserDetailsServiceImpl service = new UserDetailsServiceImpl(userRepository);

    @Test
    void existingUserIsLoadedById() {
        User user = new User();
        user.setId("u-1");
        user.setPassword("hash");
        when(userRepository.findById("u-1")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("u-1");

        assertThat(details.getUsername()).isEqualTo("u-1");
    }

    @Test
    void missingUserThrowsWithGenericMessage() {
        when(userRepository.findById("deleted-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("deleted-id"))
                .isInstanceOf(UsernameNotFoundException.class)
                .message().doesNotContain("deleted-id");
    }
}
