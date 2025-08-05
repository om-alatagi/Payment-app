package com.Project.ThemeBasedProject.Dto;


import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TxnAddMoneyDto {
    Integer userId;
    Double balance;
}
