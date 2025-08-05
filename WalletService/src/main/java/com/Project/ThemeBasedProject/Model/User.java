package com.Project.ThemeBasedProject.Model;
import com.Project.ThemeBasedProject.Model.UserType;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User  {


    private String email;
    private String name;
    private String contactNo;

    private String Authority;
    private UserType userType;
    private String password;
    private boolean isAccountNonExpired;
    private boolean isAccountNonLocked;
    private boolean isCredentialNonExpired;

    private boolean isEnabled;
   }