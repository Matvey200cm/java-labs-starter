package edu.course.lab06;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Stack<T> tests")
class StackTest {

    @Nested
    @DisplayName("Empty stack")
    class EmptyStack {

        @Test
        @DisplayName("New stack is empty")
        void isEmpty() {
            Stack<String> stack = new Stack<>();
            assertTrue(stack.isEmpty());
            assertEquals(0, stack.size());
        }

        @Test
        @DisplayName("peek on empty stack throws")
        void peekEmptyThrows() {
            Stack<Integer> stack = new Stack<>();
            assertThrows(NoSuchElementException.class, stack::peek);
        }

        @Test
        @DisplayName("pop on empty stack throws")
        void popEmptyThrows() {
            Stack<String> stack = new Stack<>();
            assertThrows(NoSuchElementException.class, stack::pop);
        }
    }

    @Nested
    @DisplayName("Push operations")
    class PushOperations {

        @Test
        @DisplayName("push and size")
        void pushAndSize() {
            Stack<String> stack = new Stack<>();
            stack.push("first");
            assertEquals(1, stack.size());
            assertFalse(stack.isEmpty());
            stack.push("second");
            assertEquals(2, stack.size());
            Stack<Integer> lalala = new Stack<>();
        }

        @Test
        @DisplayName("push null throws")
        void pushNullThrows() {
            Stack<String> stack = new Stack<>();
            assertThrows(IllegalArgumentException.class, () -> stack.push(null));
        }
    }

    @Nested
    @DisplayName("Peek operations")
    class PeekOperations {

        @Test
        @DisplayName("peek returns top without removing")
        void peekReturnsTop() {
            Stack<String> stack = new Stack<>();
            stack.push("top");
            stack.push("under");
            assertEquals("under", stack.peek());
            assertEquals(2, stack.size());
        }
    }

    @Nested
    @DisplayName("Pop operations")
    class PopOperations {

        @Test
        @DisplayName("pop returns and removes top")
        void popRemovesTop() {
            Stack<String> stack = new Stack<>();
            stack.push("first");
            stack.push("second");
            assertEquals("second", stack.pop());
            assertEquals(1, stack.size());
            assertEquals("first", stack.peek());
        }

        @Test
        @DisplayName("LIFO order with multiple types")
        void lifoOrder() {
            Stack<Integer> stack = new Stack<>();
            stack.push(10);
            stack.push(20);
            stack.push(30);
            assertEquals(30, stack.pop());
            assertEquals(20, stack.pop());
            assertEquals(10, stack.pop());
            assertTrue(stack.isEmpty());
        }
    }
}
