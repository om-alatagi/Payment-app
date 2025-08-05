package com.Project.ThemeBasedProject.Service;

import com.Project.ThemeBasedProject.Dto.WalletDto;
import com.Project.ThemeBasedProject.Model.Wallet;
import com.Project.ThemeBasedProject.Repo.WalletRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WalletServiceImpl {
    @Autowired
    public WalletRepo walletRepo;
    @Value("${Wallet.start.balance}")
    public Double startBalance;

    public Wallet addWallet(WalletDto walletDto)
    {
        Wallet wallet=Wallet.builder()
                .userId(walletDto.getUserId())
                .balance(startBalance)
                .build();
        walletRepo.save(wallet);
        return wallet;
    }
    public Wallet getWalletByUserId (Integer userId)
    {
        return walletRepo.findByUserId(userId);
    }
}
