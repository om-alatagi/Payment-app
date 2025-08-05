package com.Project.ThemeBasedProject.Controller;

import com.Project.ThemeBasedProject.Model.Wallet;
import com.Project.ThemeBasedProject.Service.WalletServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/wallets")
public class WalletController {
    @Autowired
    private WalletServiceImpl walletService;

    @GetMapping
    public Wallet getWallet(@RequestParam("userId") Integer userId) {
        return walletService.getWalletByUserId(userId);
    }
}
