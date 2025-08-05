//package com.Project.ThemeBasedProject.Controller;
//import com.Project.ThemeBasedProject.Dto.UserRequestDto;
//import com.Project.ThemeBasedProject.Service.UserService;
//import com.Project.ThemeBasedProject.model.User;
//import com.fasterxml.jackson.core.JsonProcessingException;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.Optional;
//
//@RestController
//@RequestMapping("/User")
//public class UserController {
//    @Autowired
//    private UserService userService;
//
//    @PostMapping("/addUpdate")
//    public ResponseEntity<User> addUpdateUser(@RequestBody UserRequestDto userRequestDto) throws JsonProcessingException {
//       User UpdatedUser= userService.addUpdateUser(userRequestDto);
//       if(UpdatedUser==null)
//           return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
//       return new ResponseEntity<>(UpdatedUser,HttpStatus.OK);
//
//    }
//    @GetMapping("/getUser")
//    public Optional<Optional<User>> getUser(@RequestParam("userId") Integer userId)
//    {
//        return userService.getUser(userId);
//    }
//
//}
package com.Project.ThemeBasedProject.Controller;

import com.Project.ThemeBasedProject.Dto.UserLoginDto;
import com.Project.ThemeBasedProject.Dto.UserRequestDto;
import com.Project.ThemeBasedProject.Service.UserService;
import com.Project.ThemeBasedProject.model.User;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/User")
@CrossOrigin(origins = "*") // Allow frontend requests
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/addUpdate")
    public ResponseEntity<User> addUpdateUser(@RequestBody UserRequestDto userRequestDto) throws JsonProcessingException {
        User UpdatedUser = userService.addUpdateUser(userRequestDto);
        if (UpdatedUser == null)
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        return new ResponseEntity<>(UpdatedUser, HttpStatus.OK);
    }

    @GetMapping("/getUser")
    public ResponseEntity<User> getUser(@RequestParam("userId") Integer userId) {
        Optional<User> user = userService.getUser(userId);
        return user.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    //new Code for debugging purpose
    @PostMapping("/Login")
    public ResponseEntity<?> loginUser(@RequestBody UserLoginDto userLoginDto) {
        boolean isValidUser = userService.getLoginValidity(userLoginDto);

        if (isValidUser) {
            return ResponseEntity.ok().body("{\"success\": true}");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("{\"success\": false}");
        }
    }

}
