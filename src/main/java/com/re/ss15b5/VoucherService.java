package com.re.ss15b5;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class VoucherService {
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private VoucherHistoryRepository historyRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional(rollbackFor = Exception.class)
    public void claimVoucher(Long userId, String voucherCode) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Voucher voucher = voucherRepository.findByCodeWithLock(voucherCode)
                .orElseThrow(() -> new RuntimeException("Mã Voucher không tồn tại"));

        if (!"ACTIVE".equals(voucher.getStatus()) || voucher.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Mã giảm giá đã hết hạn hoặc không khả dụng");
        }

        if (voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new RuntimeException("Rất tiếc, mã đã hết lượt sử dụng!");
        }

        if (historyRepository.existsByUserAndVoucher(user, voucher)) {
            throw new RuntimeException("Mỗi tài khoản chỉ được sử dụng mã này 1 lần");
        }

        voucher.setUsedCount(voucher.getUsedCount() + 1);
        voucherRepository.save(voucher);

        VoucherHistory history = new VoucherHistory();
        history.setUser(user);
        history.setVoucher(voucher);
        historyRepository.save(history);
    }
}
