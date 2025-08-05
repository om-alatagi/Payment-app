//package com.Project.ThemeBasedProject.Dto;
//
//import lombok.*;
//
//@Getter
//@Setter
//@AllArgsConstructor
//@NoArgsConstructor
//@Builder
//public class TxnUpdateDto {
//    Integer senderUserId;
//    Integer receiverUserId;
//    double balance;
//}
package com.Project.ThemeBasedProject.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TxnUpdateDto {
    @JsonProperty("senderUserId")
    private Integer senderUserId;

    @JsonProperty("receiverUserId")
    private Integer receiverUserId;

    @JsonProperty("balance")
    private double balance;
}

