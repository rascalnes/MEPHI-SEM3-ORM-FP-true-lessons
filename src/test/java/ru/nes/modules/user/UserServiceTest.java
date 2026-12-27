package ru.nes.modules.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.nes.common.exception.ConflictException;
import ru.nes.common.exception.NotFoundException;
import ru.nes.modules.user.dto.UserRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks UserService userService;

    @Test
    void create_duplicateEmail_throwsConflict() {
        when(userRepository.existsByEmail("dup@x.com")).thenReturn(true);
        assertThatThrownBy(() -> userService.create(
                new UserRequest("A", "dup@x.com", User.Role.STUDENT)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void getById_notFound_throwsNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void delete_notFound_throwsNotFound() {
        when(userRepository.existsById(999L)).thenReturn(false);
        assertThatThrownBy(() -> userService.delete(999L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_duplicateEmail_throwsConflict() {
        User existing = User.builder().id(1L).name("A").email("a@x.com").role(User.Role.STUDENT).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("other@x.com")).thenReturn(true);
        assertThatThrownBy(() -> userService.update(1L,
                new UserRequest("A", "other@x.com", User.Role.STUDENT)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void delete_existing_delegatesToRepository() {
        when(userRepository.existsById(1L)).thenReturn(true);
        userService.delete(1L);
        verify(userRepository).deleteById(1L);
    }
}