package com.Project.ThemeBasedProject.Repo;

import com.Project.ThemeBasedProject.Model.Txn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TxnRepo extends JpaRepository<Txn,Integer> {
    Optional<Txn> findById(Integer id);
}
