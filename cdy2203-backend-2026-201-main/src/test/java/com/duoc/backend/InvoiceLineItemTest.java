package com.duoc.backend;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvoiceLineItemTest {

    @Test
    void debeCalcularTotalDeLineaConCantidadYPrecio() {
        InvoiceLineItem item = new InvoiceLineItem(
                InvoiceLineItemType.SERVICE,
                "Consulta",
                3,
                new BigDecimal("10.00")
        );

        item.recalculateLineTotal();

        assertEquals(new BigDecimal("30.00"), item.getLineTotal());
    }

    @Test
    void debeCalcularTotalDeLineaEnCeroCuandoFaltanValores() {
        InvoiceLineItem item = new InvoiceLineItem();

        item.recalculateLineTotal();

        assertEquals(BigDecimal.ZERO, item.getLineTotal());
    }
}