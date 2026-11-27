package com.example.userservice.service.impl;

import com.example.userservice.dto.request.CreateUserRequest;
import com.example.userservice.dto.response.UserResponse;
import com.example.userservice.entity.User;
import com.example.userservice.event.UserCreatedEvent;
import com.example.userservice.exception.ResourceNotFoundException;
import com.example.userservice.kafka.UserEventProducer;
import com.example.userservice.mapper.UserMapper;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.service.UserService;
import org.springframework.stereotype.Service;
//import com.springframework.userservice.exception.ResourceNotFoundException;

import java.util.List;

@Service
// @RequiredArgsConstructor // : this come from lombok if we don't want to write constructor we can use this lombok annotation.
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserEventProducer userEventProducer;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, UserEventProducer userEventProducer) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userEventProducer = userEventProducer;
    }


    @Override
    public UserResponse createUser(CreateUserRequest request) {
        User user = userMapper.toEntity(request);
        User savedUser = userRepository.save(user);

        UserCreatedEvent userCreatedEvent = new UserCreatedEvent(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getName(),
                savedUser.getPhone()
        );

        userEventProducer.publishUserCreated(userCreatedEvent);

        System.out.println("User Event sent for User Email "+userCreatedEvent.email()+" , User Number : "+userCreatedEvent.mobileNumber());

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("User not Found With ID "+id)
        );

        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public UserResponse updateUser(Long id, CreateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("User not found with id "+id)
                );

        user.setName(request.name());
        user.setEmail(request.email());
        user.setPhone(request.phone());
        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("User not found with id "+id)
                );

        userRepository.delete(user);

    }
}
