package com.example.project.service;

import com.example.project.exception.NotFoundException;
import com.example.project.model.dto.request.CreateUserRequest;
import com.example.project.model.dto.request.UserRegister;
import com.example.project.model.entity.User;
import com.example.project.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;


    // Tạo tài khoản trùng email
    @Test
    void createUserExistEmail() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("vankien@gmail")
                .build();
        Mockito.when(userRepository.existsByEmailAndIdNot(request.getEmail(), null))
                .thenReturn(true);
        Assertions.assertThrows(RuntimeException.class, () -> userService.createUser(request));
    }

    // Tạo tài khoản trùng số điện thoại
    @Test
    void createUserExistPhone() {
        CreateUserRequest request = CreateUserRequest.builder()
                .phone("0329959090")
                .build();
        Mockito.when(userRepository.existsByPhoneAndIdNot(request.getPhone(), null))
                .thenThrow(RuntimeException.class);
        Assertions.assertThrows(RuntimeException.class, () -> userService.createUser(request));
    }

    // Tạo tài khoan thành công
    @Test
    void createUserSuccess() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("vankien@gmail")
                .password("123456")
                .build();
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();
        Mockito.when(userRepository.save(Mockito.any(User.class)))
                .thenReturn(user);
        User result = userService.createUser(request);
        Assertions.assertEquals(user, result);
    }

    @Test
    void findByIdNotFound() {
        Mockito.when(userRepository.findById(1L))
                .thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> userService.findById(1L));
    }

    @Test
    void findByIdSuccess(){
        User user = User.builder().id(1L).build();
        Mockito.when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        User result = userService.findById(1L);
        Assertions.assertEquals(user, result);
    }
}
