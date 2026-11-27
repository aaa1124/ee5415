package com.example.lab.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SplitCalculatorTest {
    @Test
    public void splitIsCorrect() {
        assertEquals(27.5, SplitCalculator.perPerson(100, 4, 10), 0.001);
    }
}
