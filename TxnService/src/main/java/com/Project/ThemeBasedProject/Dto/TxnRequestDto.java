package com.Project.ThemeBasedProject.Dto;

import com.Project.ThemeBasedProject.Model.TxnStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TxnRequestDto {
    private Integer receiverContact;
    private Integer senderContact;
    private Double amount;
}
