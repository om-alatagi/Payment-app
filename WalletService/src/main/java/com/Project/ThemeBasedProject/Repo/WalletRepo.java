package com.Project.ThemeBasedProject.Repo;

import com.Project.ThemeBasedProject.Model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface WalletRepo extends JpaRepository<Wallet,Integer> {
    Wallet findByUserId(Integer userId);

    @Transactional
    @Modifying
    @Query("UPDATE Wallet w SET w.balance = w.balance+ :amount WHERE w.userId = :userId")
    void updateWallet(Integer userId, Double amount);


}
