//package com.Project.ThemeBasedProject.Service;
//
//import com.Project.ThemeBasedProject.Dto.UserRequestDto;
//import com.Project.ThemeBasedProject.Repos.UserRepo;
//import com.Project.ThemeBasedProject.model.User;
//import com.Project.ThemeBasedProject.model.UserType;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.ThemeBasedProject.CommonConstants;
//import org.json.simple.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.kafka.core.KafkaTemplate;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.util.Optional;
//
//@Service
//public class UserService implements UserDetailsService {
//
//    @Value("${user.authority}")
//    private String userAuthority;
//
//    @Value("${admin.authority}")
//    private String adminAuthority;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    @Autowired
//    private KafkaTemplate<String, String> kafkaTemplate;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    @Autowired
//    private UserRepo userRepo;
//
//    public User addUpdateUser(UserRequestDto userRequestDto) throws JsonProcessingException {
//        User user = User.builder()
//                .email(userRequestDto.getEmail())
//                .name(userRequestDto.getName())
//                .userType(UserType.USER)
//                .Authority(userAuthority)
//                .contactNo(userRequestDto.getContactNo())
//                .password(passwordEncoder.encode(userRequestDto.getPassword()))
//                .isAccountNonLocked(true)
//                .isEnabled(true)
//                .isCredentialNonExpired(true)
//                .isAccountNonExpired(true)
//                .build();
//
//        User check = userRepo.findBycontactNo(user.getEmail());
//        JSONObject currentUser = new JSONObject();
//        currentUser.put(CommonConstants.ContactNo, user.getContactNo());
//        currentUser.put(CommonConstants.Name, user.getName());
//        currentUser.put(CommonConstants.Email, user.getEmail());
//        if(check==null)
//        currentUser.put(CommonConstants.IsNewUser,true);
//
//        user = userRepo.save(user);
//        currentUser.put(CommonConstants.User_Id, user.getId());
//
//        kafkaTemplate.send(CommonConstants.USER_ALTERATION_TOPIC, objectMapper.writeValueAsString(currentUser));
//
//        return user;
//    }
//
//    @Override
//    public UserDetails loadUserByUsername(String contactNo) throws UsernameNotFoundException {
//        User user = userRepo.findBycontactNo(contactNo);
//        if (user == null) {
//            throw new UsernameNotFoundException("User not found with contact number: " + contactNo);
//        }
//        return user;
//    }
//
//    public Optional<Optional<User>> getUser(Integer userId) {
//        return Optional.of(userRepo.findById(userId));
//    }
//}
package com.Project.ThemeBasedProject.Service;

import com.Project.ThemeBasedProject.Dto.UserLoginDto;
import com.Project.ThemeBasedProject.Dto.UserRequestDto;
import com.Project.ThemeBasedProject.Repos.UserRepo;
import com.Project.ThemeBasedProject.model.User;
import com.Project.ThemeBasedProject.model.UserType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ThemeBasedProject.CommonConstants;
import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService implements UserDetailsService {

    @Value("${user.authority}")
    private String userAuthority;

    @Value("${admin.authority}")
    private String adminAuthority;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepo userRepo;

    public User addUpdateUser(UserRequestDto userRequestDto) throws JsonProcessingException {
        User user = User.builder()
                .email(userRequestDto.getEmail())
                .name(userRequestDto.getName())
                .userType(UserType.USER)
                .Authority(userAuthority)
                .contactNo(userRequestDto.getContactNo())
                .password(passwordEncoder.encode(userRequestDto.getPassword()))
                .isAccountNonLocked(true)
                .isEnabled(true)
                .isCredentialNonExpired(true)
                .isAccountNonExpired(true)
                .build();

        User check = userRepo.findByContactNo(user.getContactNo());
        JSONObject currentUser = new JSONObject();
        currentUser.put(CommonConstants.ContactNo, user.getContactNo());
        currentUser.put(CommonConstants.Name, user.getName());
        currentUser.put(CommonConstants.Email, user.getEmail());
        if (check == null)
            currentUser.put(CommonConstants.IsNewUser, true);

        user = userRepo.save(user);
        currentUser.put(CommonConstants.User_Id, user.getId());

        try {
            kafkaTemplate.send(CommonConstants.USER_ALTERATION_TOPIC, objectMapper.writeValueAsString(currentUser));
        } catch (JsonProcessingException e) {
            System.err.println("Error serializing Kafka message: " + e.getMessage());
        }

        return user;
    }

    @Override
    public UserDetails loadUserByUsername(String contactNo) throws UsernameNotFoundException {
        User user = userRepo.findByContactNo(contactNo);
        if (user == null) {
            throw new UsernameNotFoundException("User not found with contact number: " + contactNo);
        }
        return user;
    }

    public Optional<User> getUser(Integer userId) {
        return userRepo.findById(userId);
    }

    public boolean getLoginValidity(UserLoginDto userLoginDto) {
        Integer userId = userLoginDto.getUserId();
        String rawPassword = userLoginDto.getPassword();

        Optional<User> optionalUser = userRepo.findById(userId);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();

            // Compare the raw password with the stored hashed password
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {
                return true;
            }
        }

        return false;
    }

}

