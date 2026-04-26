package com.re.ss15b5;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoucherHistoryRepository extends JpaRepository<VoucherHistory, Long> {
    boolean existsByUserAndVoucher(User user, Voucher voucher);
}
