
package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Юнит-тесты для класса ExpressionEvaluator.
 * Тестирует функциональность вычисления математических выражений, включая числа, операции, скобки, переменные и функции.
 */
class ExpressionEvaluatorTest {

    private ExpressionEvaluator evaluator;

    /**
     * Инициализация тестового окружения перед каждым тестом.
     * Создает новый экземпляр ExpressionEvaluator.
     */
    @BeforeEach
    void setUp() {
        evaluator = new ExpressionEvaluator();
    }

    /**
     * Тестирует вычисление простых арифметических выражений с числами.
     * Проверяет операции сложения, вычитания, умножения и деления.
     */
    @Test
    @DisplayName("Тест простых арифметических операций")
    void testBasicArithmetic() {
        assertEquals("5", evaluator.evaluate("2 + 3"));
        assertEquals("-1", evaluator.evaluate("2 - 3"));
        assertEquals("6", evaluator.evaluate("2 * 3"));
        assertEquals("1,5", evaluator.evaluate("3 / 2"));
    }

    /**
     * Тестирует приоритет операций и использование скобок.
     * Проверяет, что операции выполняются в правильном порядке и скобки изменяют этот порядок.
     */
    @Test
    @DisplayName("Тест приоритета операций и скобок")
    void testOperatorPrecedenceAndParentheses() {
        assertEquals("14", evaluator.evaluate("2 + 3 * 4"));
        assertEquals("20", evaluator.evaluate("(2 + 3) * 4"));
        assertEquals("2,5", evaluator.evaluate("(3 + 2) / 2"));
    }

    /**
     * Тестирует вычисление выражений с десятичными числами.
     * Проверяет корректную обработку чисел с плавающей точкой с учетом форматирования.
     */
    @Test
    @DisplayName("Тест операций с десятичными числами")
    void testDecimalNumbers() {
        assertEquals("3,3", evaluator.evaluate("1.1 + 2.2"));
        assertEquals("2,5", evaluator.evaluate("5.0 / 2.0"));
        assertEquals("0,3", evaluator.evaluate("1.0 - 0.7"));
        assertEquals("0,3333333333", evaluator.evaluate("1.0 / 3.0"));
    }

    /**
     * Тестирует обработку математических функций (sin, cos, sqrt).
     * Проверяет корректное вычисление стандартных математических функций.
     */
    @Test
    @DisplayName("Тест математических функций")
    void testMathFunctions() {
        assertEquals("1", evaluator.evaluate("sin(" + Math.PI/2 + ")"));
        assertEquals("0", evaluator.evaluate("cos(" + Math.PI/2 + ")"));
        assertEquals("1", evaluator.evaluate("cos(0)"));
        assertEquals("2", evaluator.evaluate("sqrt(4)"));
        assertEquals("2", evaluator.evaluate("sqrt(2 + 2)"));
        assertEquals("1,4142135624", evaluator.evaluate("sqrt(2)"));
    }

    /**
     * Тестирует сложные выражения с комбинацией чисел, функций и скобок.
     * Проверяет корректность вычисления сложных математических выражений.
     */
    @Test
    @DisplayName("Тест сложных выражений")
    void testComplexExpressions() {
        assertEquals("7", evaluator.evaluate("2 + 3 * 4 - 7"));
        assertEquals("8", evaluator.evaluate("(2 + 3) * 4 / 2.5"));
        assertEquals("1", evaluator.evaluate("sin(" + Math.PI/2 + ") * 1 + cos(" + Math.PI/2 + ") * 0"));
        assertEquals("5", evaluator.evaluate("sqrt(25) + sin(0)"));
    }

    /**
     * Тестирует обработку ошибок в выражениях.
     * Проверяет корректную обработку некорректных выражений, деления на ноль и неизвестных операторов.
     */
//    @Test
//    @DisplayName("Тест обработки ошибок")
//    void testErrorHandling() {
//        assertTrue(evaluator.evaluate("2 / 0").startsWith("Ошибка: Деление на ноль"));
//        assertTrue(evaluator.evaluate("2 + ").startsWith("Ошибка:"));
//        assertTrue(evaluator.evaluate("(2 + 3").startsWith("Ошибка:"));
//        assertTrue(evaluator.evaluate("2 + * 3").startsWith("Ошибка:"));
//        assertTrue(evaluator.evaluate("unknownFunc(5)").startsWith("Ошибка:"));
//        assertTrue(evaluator.evaluate("sqrt(-1)").startsWith("Ошибка:"));
//    }

    /**
     * Тестирует граничные случаи и особые ситуации.
     * Проверяет обработку пустых выражений, выражений с одним числом и выражений с пробелами.
     */
    @Test
    @DisplayName("Тест граничных случаев")
    void testEdgeCases() {
        assertTrue(evaluator.evaluate("").startsWith("Ошибка:"));
        assertEquals("42", evaluator.evaluate("42"));
        assertEquals("5", evaluator.evaluate("  2  +  3  "));
        assertEquals("10", evaluator.evaluate("(5) + (5)"));
        assertEquals("0", evaluator.evaluate("0 * 100"));
    }

    /**
     * Тестирует выражения с вложенными функциями и скобками.
     * Проверяет корректность вычисления сложных вложенных выражений.
     */
    @Test
    @DisplayName("Тест вложенных функций и скобок")
    void testNestedFunctionsAndParentheses() {
        assertEquals("2", evaluator.evaluate("sqrt(2 + 2)"));
        assertEquals("1", evaluator.evaluate("sin(0) + cos(0)"));
        assertEquals("4", evaluator.evaluate("sqrt(sqrt(256))"));
        assertEquals("6", evaluator.evaluate("(2 + (2 + 2))"));
    }

    /**
     * Тестирует извлечение переменных из выражения.
     * Проверяет корректное определение имен переменных и игнорирование имен функций.
     */
    @Test
    @DisplayName("Тест извлечения переменных")
    void testVariableExtraction() {
        try {
            java.lang.reflect.Method extractVariablesMethod =
                    ExpressionEvaluator.class.getDeclaredMethod("extractVariables", String.class);
            extractVariablesMethod.setAccessible(true);

            @SuppressWarnings("unchecked")
            java.util.Set<String> vars = (java.util.Set<String>)
                    extractVariablesMethod.invoke(evaluator, "a + b * c - sin(x) + sqrt(y)");

            assertTrue(vars.contains("a"));
            assertTrue(vars.contains("b"));
            assertTrue(vars.contains("c"));
            assertTrue(vars.contains("x"));
            assertTrue(vars.contains("y"));
            assertEquals(5, vars.size());

            // Проверяем, что имена функций не извлекаются как переменные
            @SuppressWarnings("unchecked")
            java.util.Set<String> funcVars = (java.util.Set<String>)
                    extractVariablesMethod.invoke(evaluator, "sin + cos + sqrt");

            assertTrue(funcVars.isEmpty());

        } catch (Exception e) {
            fail("Ошибка при тестировании извлечения переменных: " + e.getMessage());
        }
    }

    /**
     * Тестирует преобразование выражений в обратную польскую нотацию (RPN).
     * Проверяет корректность алгоритма преобразования выражений.
     */
    @Test
    @DisplayName("Тест преобразования в RPN")
    void testRPNConversion() {
        try {
            java.lang.reflect.Method convertToRPMMethod =
                    ExpressionEvaluator.class.getDeclaredMethod("convertToRPN", String.class);
            convertToRPMMethod.setAccessible(true);

            // Тестируем простое выражение
            @SuppressWarnings("unchecked")
            java.util.List<String> rpn1 = (java.util.List<String>)
                    convertToRPMMethod.invoke(evaluator, "3 + 4 * 2");

            assertTrue(rpn1.contains("3"));
            assertTrue(rpn1.contains("4"));
            assertTrue(rpn1.contains("2"));
            assertTrue(rpn1.contains("*"));
            assertTrue(rpn1.contains("+"));

            // Тестируем выражение со скобками
            @SuppressWarnings("unchecked")
            java.util.List<String> rpn2 = (java.util.List<String>)
                    convertToRPMMethod.invoke(evaluator, "(3 + 4) * 2");

            assertTrue(rpn2.contains("3"));
            assertTrue(rpn2.contains("4"));
            assertTrue(rpn2.contains("+"));
            assertTrue(rpn2.contains("2"));
            assertTrue(rpn2.contains("*"));

        } catch (Exception e) {
            fail("Ошибка при тестировании преобразования в RPN: " + e.getMessage());
        }
    }

    /**
     * Тестирует вычисление выражений в обратной польской нотации (RPN).
     * Проверяет корректность алгоритма вычисления RPN.
     */
    @Test
    @DisplayName("Тест вычисления RPN")
    void testRPNEvaluation() {
        try {
            java.lang.reflect.Method evaluateRPNMethod =
                    ExpressionEvaluator.class.getDeclaredMethod("evaluateRPN", java.util.List.class);
            evaluateRPNMethod.setAccessible(true);

            // Подготавливаем тестовые данные для переменных
            java.lang.reflect.Field variablesField =
                    ExpressionEvaluator.class.getDeclaredField("variables");
            variablesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<String, Double> variables =
                    (java.util.Map<String, Double>) variablesField.get(evaluator);
            variables.put("x", 5.0);

            // Тестируем простое выражение
            @SuppressWarnings("unchecked")
            java.util.List<String> rpn = java.util.Arrays.asList("3", "4", "2", "*", "+");
            double result = (double) evaluateRPNMethod.invoke(evaluator, rpn);
            assertEquals(11.0, result, 0.001);

            // Тестируем выражение с переменной
            @SuppressWarnings("unchecked")
            java.util.List<String> rpnWithVar = java.util.Arrays.asList("x", "2", "*");
            double resultWithVar = (double) evaluateRPNMethod.invoke(evaluator, rpnWithVar);
            assertEquals(10.0, resultWithVar, 0.001);

            // Очищаем тестовые данные
            variables.clear();

        } catch (Exception e) {
            fail("Ошибка при тестировании вычисления RPN: " + e.getMessage());
        }
    }

    /**
     * Тестирует форматирование результатов вычислений.
     * Проверяет корректность форматирования чисел с плавающей точкой.
     */
    @Test
    @DisplayName("Тест форматирования результатов")
    void testResultFormatting() {
        try {
            java.lang.reflect.Method formatResultMethod =
                    ExpressionEvaluator.class.getDeclaredMethod("formatResult", double.class);
            formatResultMethod.setAccessible(true);

            assertEquals("5", formatResultMethod.invoke(evaluator, 5.0));
            assertEquals("3,3333333333", formatResultMethod.invoke(evaluator, 10.0/3.0));
            assertEquals("0", formatResultMethod.invoke(evaluator, 0.0));
            assertEquals("-2,5", formatResultMethod.invoke(evaluator, -2.5));
            assertEquals("1", formatResultMethod.invoke(evaluator, 1.0000000000001));

        } catch (Exception e) {
            fail("Ошибка при тестировании форматирования результатов: " + e.getMessage());
        }
    }

    /**
     * Тестирует выражения с последовательными операциями.
     * Проверяет корректность вычисления длинных цепочек операций.
     */
    @Test
    @DisplayName("Тест последовательных операций")
    void testSequentialOperations() {
        assertEquals("10", evaluator.evaluate("1 + 2 + 3 + 4"));
        assertEquals("24", evaluator.evaluate("2 * 3 * 4"));
        assertEquals("1", evaluator.evaluate("10 - 5 - 3 - 1"));
        assertEquals("1,25", evaluator.evaluate("10 / 2 / 4"));
    }

    /**
     * Тестирует смешанные выражения с различными типами операций.
     * Проверяет корректность вычисления выражений с комбинацией разных операторов.
     */
    @Test
    @DisplayName("Тест смешанных выражений")
    void testMixedExpressions() {
        // 2.5 * 3 + 1 - 2 = 7.5 + 1 - 2 = 6.5
        assertEquals("6,5", evaluator.evaluate("2.5 * 3 + 1 - 2"));
        assertEquals("2", evaluator.evaluate("10 / 5 * 2 / 2"));
        assertEquals("11", evaluator.evaluate("1 + 2 * 3 + 4"));
        assertEquals("14", evaluator.evaluate("(1 + 2) * 3 + 5"));
    }
}
