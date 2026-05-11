package com.duoc.backend;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceTest {

    @Test
    void debeCalcularTotalesConIva() {
        Invoice invoice = new Invoice();
        invoice.setVatRate(new BigDecimal("0.18"));
        invoice.setItems(List.of(
                new InvoiceLineItem(InvoiceLineItemType.SERVICE, "Consulta", 2, new BigDecimal("10.00")),
                new InvoiceLineItem(InvoiceLineItemType.MEDICATION, "Medicamento", 1, new BigDecimal("5.50"))
        ));

        invoice.calculateTotals();

        assertEquals(new BigDecimal("25.50"), invoice.getSubtotal());
        assertEquals(0, new BigDecimal("4.5900").compareTo(invoice.getVatAmount()));
        assertEquals(0, new BigDecimal("30.0900").compareTo(invoice.getTotal()));
    }

    @Test
    void debeCalcularTotalesSinIva() {
        Invoice invoice = new Invoice();
        invoice.setItems(List.of(
                new InvoiceLineItem(InvoiceLineItemType.SERVICE, "Consulta", 2, new BigDecimal("10.00")),
                new InvoiceLineItem(InvoiceLineItemType.MEDICATION, "Medicamento", 1, new BigDecimal("5.50"))
        ));

        invoice.calculateTotals();

        assertEquals(new BigDecimal("25.50"), invoice.getSubtotal());
        assertEquals(0, BigDecimal.ZERO.compareTo(invoice.getVatAmount()));
        assertEquals(new BigDecimal("25.50"), invoice.getTotal());
    }
}