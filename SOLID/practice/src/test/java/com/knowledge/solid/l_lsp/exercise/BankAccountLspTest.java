package com.knowledge.solid.l_lsp.exercise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Bộ Unit Test cho bài tập LSP (BankAccount & FixedTermAccount).
 *
 * Lưu ý test thứ 3 (fixedTermAccountCurrentlyViolatesLsp):
 * Nó đang chứng minh lỗi thiết kế hiện tại — FixedTermAccount là BankAccount nhưng lại crash
 * khi đưa vào WithdrawalService!
 * Sau khi bạn refactor tách Account và WithdrawableAccount, hãy sửa lại test sao cho:
 * - CheckingAccount rút & nạp tiền bình thường qua WithdrawalService.
 * - FixedTermAccount nạp tiền & kiểm tra số dư bình thường qua Account, và KHÔNG còn method withdraw() gây lỗi.
 */
class BankAccountLspTest {

    @Test
    void regularBankAccountSupportsDepositAndWithdrawal() {
        BankAccount account = new BankAccount("ACC-001", 1_000_000);
        WithdrawalService withdrawalService = new WithdrawalService();

        account.deposit(500_000);
        withdrawalService.processWithdrawal(account, 300_000);

        assertEquals(1_200_000, account.getBalance(), 0.01);
    }

    @Test
    void fixedTermAccountSupportsDeposit() {
        FixedTermAccount fixedTermAccount = new FixedTermAccount("FIX-001", 5_000_000);
        fixedTermAccount.deposit(1_000_000);

        assertEquals(6_000_000, fixedTermAccount.getBalance(), 0.01);
    }

    @Test
    void fixedTermAccountCurrentlyViolatesLspWhenPassedToWithdrawalService() {
        BankAccount fixedTermAccount = new FixedTermAccount("FIX-002", 5_000_000);
        WithdrawalService withdrawalService = new WithdrawalService();

        // TODO (Sau khi refactor LSP): Thay thế test này bằng thiết kế đúng kiểu (compile-time safety)
        assertThrows(
                UnsupportedOperationException.class,
                () -> withdrawalService.processWithdrawal(fixedTermAccount, 1_000_000)
        );
    }
}
