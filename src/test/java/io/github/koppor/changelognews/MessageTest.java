package io.github.koppor.changelognews;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class MessageTest {

    @Test
    void everyConstantHasATextAndEveryTextAConstant() {
        Set<String> constants = Arrays.stream(Message.values()).map(Message::name).collect(Collectors.toSet());
        assertEquals(constants, Message.BUNDLE.keySet());
    }

    @Test
    void countsUseSingularAndPlural() {
        assertEquals("What's new: showing 1 change at abc. Close the window to continue.", Message.SHOWING.format(1, "abc"));
        assertEquals("What's new: showing 2 changes at abc. Close the window to continue.", Message.SHOWING.format(2, "abc"));
    }
}
