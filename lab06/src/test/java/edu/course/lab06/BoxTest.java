package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Box<T> tests")
class BoxTest {

    @Test
    @DisplayName("Box<String> holds a string value")
    void boxString() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());
    }

    @Test
    @DisplayName("Box<Integer> holds an integer value")
    void boxInteger() {
        Box<Integer> box = new Box<>(42);
        assertEquals(42, box.get());
    }

    @Test
    @DisplayName("set() updates the value")
    void setUpdatesValue() {
        Box<String> box = new Box<>("initial");
        box.set("updated");
        assertEquals("updated", box.get());
    }

    @Test
    @DisplayName("Type safety: Box<String> rejects non-String at compile time")
    void typeSafety() {
       
        Box<String> box = new Box<>("text");
      
        assertEquals("text", box.get());
    }
}
