package com.resolveai.user.service;
import org.springframework.stereotype.Service;
import com.resolveai.user.repository.UserRepository;
import com.resolveai.user.repository.RoleRepository;
import com.resolveai.user.mapper.UserMapper;

@Service
public class UserService{

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,RoleRepository roleRepository,UserMapper userMapper){
        this.userRepository=userRepository;
        this.roleRepository=roleRepository;
        this.userMapper=userMapper;
    }
}