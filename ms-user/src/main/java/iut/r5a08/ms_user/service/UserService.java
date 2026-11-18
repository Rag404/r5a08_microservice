package iut.r5a08.ms_user.service;

import iut.r5a08.ms_user.dto.UserRequestDTO;
import iut.r5a08.ms_user.dto.UserResponseDTO;
import iut.r5a08.ms_user.exception.UserNotFoundException;
import iut.r5a08.ms_user.mapper.UserMapper;
import iut.r5a08.ms_user.model.User;
import iut.r5a08.ms_user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public UserResponseDTO createUser(UserRequestDTO request) {
        User userToSave = userMapper.map(request);
        User savedUser = userRepository.save(userToSave);
        return userMapper.map(savedUser);
    }

    public UserResponseDTO getUser(Long id) {
        return userRepository.findById(id)
                .map(userMapper::map)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public List<UserResponseDTO> getUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::map)
                .toList();
    }
}