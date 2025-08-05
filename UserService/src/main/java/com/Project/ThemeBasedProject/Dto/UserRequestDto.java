package com.Project.ThemeBasedProject.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


//
// *  @Id
// *     @GeneratedValue(strategy= GenerationType.IDENTITY)
// *     private Integer id;
// *     @Column(unique = true,nullable = false)
// *     private String email;
// *     @Column(nullable = false)
// *     private String name;
// *     @Column(unique = true,nullable = false)
// *     private String ContactNo;
// *     private String Authority;
// *     private UserType userType;
// *     private String password;
// */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRequestDto {
    @NotBlank(message ="Email should be provided")
    private String email;
    @NotBlank(message = "Name should be provided")
    private String name;
    @NotBlank(message = "ContactNo should be provided")
    private String ContactNo;
    @NotBlank(message = "Password should be provided")
    private String password;
}
