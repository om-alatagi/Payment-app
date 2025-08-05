package com.Project.ThemeBasedProject.Dto;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WalletDto {
    private Integer userId;
    private Double balance;
}
