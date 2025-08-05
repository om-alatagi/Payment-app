package com.Project.ThemeBasedProject.Controller;

import com.Project.ThemeBasedProject.Dto.TxnAddMoneyDto;
import com.Project.ThemeBasedProject.Dto.TxnRequestDto;
import com.Project.ThemeBasedProject.Model.Txn;
import com.Project.ThemeBasedProject.Service.TxnServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/txns")
public class TxnController {
    @Autowired
    private TxnServiceImpl txnService;

    @PostMapping("/send")
    public Txn createTxn(@RequestBody TxnRequestDto txnRequestDto) throws JsonProcessingException {
        return txnService.createTxn(txnRequestDto);
    }

    @PostMapping("/AddMoney")
    public Txn addMoney(@RequestBody TxnAddMoneyDto txnAddMoneyDto) throws JsonProcessingException{
        return txnService.addMoney(txnAddMoneyDto);
    }
}
