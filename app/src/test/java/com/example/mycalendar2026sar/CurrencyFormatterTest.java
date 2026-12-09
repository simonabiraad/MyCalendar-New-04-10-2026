package com.example.mycalendar2026sar;

import org.junit.Test;
import static org.junit.Assert.*;

public class CurrencyFormatterTest {

    @Test
    public void testFormatUsdAndEurAmounts() {
        assertEquals("100.00", CurrencyFormatter.formatUsdEurAmount(100));
        assertEquals("1,000.00", CurrencyFormatter.formatUsdEurAmount(1000));
        assertEquals("10,000.00", CurrencyFormatter.formatUsdEurAmount(10000));
        assertEquals("100,000.00", CurrencyFormatter.formatUsdEurAmount(100000));
        assertEquals("1,000,000.00", CurrencyFormatter.formatUsdEurAmount(1000000));
        assertEquals("10,000,000.00", CurrencyFormatter.formatUsdEurAmount(10000000));
        assertEquals("100,000,000.00", CurrencyFormatter.formatUsdEurAmount(100000000));
        assertEquals("1,000,000,000.00", CurrencyFormatter.formatUsdEurAmount(1000000000));
    }

    @Test
    public void testFormatAmount_WithCurrency() {
        assertEquals("10,000.00 USD", CurrencyFormatter.formatAmount(10000, "USD"));
        assertEquals("10,000.00 EUR", CurrencyFormatter.formatAmount(10000, "EUR"));
        assertEquals("250.000.000 LBP", CurrencyFormatter.formatAmount(250000000, "LBP"));
    }

    @Test
    public void testParseAmount() {
        assertEquals(100.0, CurrencyFormatter.parseAmount("100.00"), 0.001);
        assertEquals(1000.0, CurrencyFormatter.parseAmount("1,000.00"), 0.001);
        assertEquals(10000.0, CurrencyFormatter.parseAmount("10,000.00"), 0.001);
        assertEquals(1000000.0, CurrencyFormatter.parseAmount("1,000,000.00"), 0.001);
        assertEquals(1000000000.0, CurrencyFormatter.parseAmount("1,000,000,000.00"), 0.001);
        assertEquals(1000.0, CurrencyFormatter.parseAmount("1.000"), 0.001);
        assertEquals(250000000.0, CurrencyFormatter.parseAmount("250.000.000"), 0.001);
        assertEquals(10000.50, CurrencyFormatter.parseAmount("10.000,50"), 0.001);
        assertEquals(10000.50, CurrencyFormatter.parseAmount("10,000.50"), 0.001);
    }
}

