package com.makc.bankrest.transfer.repository;

import com.makc.bankrest.transfer.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}