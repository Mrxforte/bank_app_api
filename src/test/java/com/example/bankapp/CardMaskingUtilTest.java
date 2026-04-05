package com.example.bankapp;

import com.example.bankapp.common.util.CardMaskingUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CardMaskingUtilTest {

    @Test
    void shouldMaskCardNumber() {
        String masked = CardMaskingUtil.mask("1234567812345678");
        Assertions.assertEquals("**** **** **** 5678", masked);
    }
}
