package org.example;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Класс для вычисления математических выражений, поддерживающий числа, операции, скобки, переменные и функции.
 * Выражения парсятся в обратную польскую нотацию (RPN) и затем вычисляются.
 * Поддерживаются функции sin, cos, sqrt и пользовательские переменные, значения которых запрашиваются у пользователя.
 */
public class ExpressionEvaluator {
    /** Хранит значения переменных, введенных пользователем. */
    private final Map<String, Double> variables = new HashMap<>();
    /** Хранит поддерживаемые математические функции (sin, cos, sqrt). */
    private final Map<String, MathFunction> functions = new HashMap<>();

    /**
     * Функциональный интерфейс для представления математических функций с одним аргументом.
     */
    @FunctionalInterface
    interface MathFunction {
        /**
         * Применяет функцию к переданному значению.
         * @param x аргумент функции
         * @return результат применения функции
         */
        double apply(double x);
    }

    /**
     * Конструктор, инициализирующий поддерживаемые функции (sin, cos, sqrt).
     */
    public ExpressionEvaluator() {
        functions.put("sin", Math::sin);
        functions.put("cos", Math::cos);
        functions.put("sqrt", Math::sqrt);
    }

    /**
     * Вычисляет значение математического выражения.
     * Если выражение содержит переменные, запрашивает их значения у пользователя.
     * @param expression строка с математическим выражением
     * @return строковое представление результата или сообщение об ошибке
     */
    public String evaluate(String expression) {
        try {
            // Извлечение переменных
            Set<String> vars = extractVariables(expression);
            Scanner scanner = new Scanner(System.in);
            for (String var : vars) {
                if (!variables.containsKey(var)) {
                    System.out.print("Введите значение для переменной " + var + ": ");
                    double value = scanner.nextDouble();
                    variables.put(var, value);
                }
            }

            // Парсинг и вычисление
            List<String> rpn = convertToRPN(expression);
            double result = evaluateRPN(rpn);

            // Форматирование результата для избежания проблем с плавающей точкой
            return formatResult(result);
        } catch (Exception e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    /**
     * Форматирует результат вычисления для избежания проблем с плавающей точкой.
     * @param result результат вычисления
     * @return отформатированная строка результата
     */
    private String formatResult(double result) {
        // Округляем до 10 знаков после запятой для избежания погрешности
        if (Math.abs(result - Math.round(result)) < 1e-10) {
            return String.valueOf(Math.round(result));
        } else {
            // Форматируем до 10 знаков и убираем лишние нули
            String formatted = String.format("%.10f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }

    /**
     * Извлекает имена переменных из выражения, исключая имена функций.
     * @param expression строка с математическим выражением
     * @return множество имен переменных
     */
    private Set<String> extractVariables(String expression) {
        Set<String> vars = new HashSet<>();
        Pattern pattern = Pattern.compile("\\b[a-zA-Z]+\\b");
        Matcher matcher = pattern.matcher(expression);
        while (matcher.find()) {
            String var = matcher.group();
            if (!functions.containsKey(var)) {
                vars.add(var);
            }
        }
        return vars;
    }

    /**
     * Преобразует выражение в обратную польскую нотацию (RPN).
     * @param expression строка с математическим выражением
     * @return список токенов в RPN
     * @throws IllegalArgumentException если выражение некорректно
     */
    private List<String> convertToRPN(String expression) {
        List<String> output = new ArrayList<>();
        Stack<String> stack = new Stack<>();
        StringBuilder number = new StringBuilder();
        StringBuilder variable = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isWhitespace(c)) continue;

            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else if (Character.isLetter(c)) {
                variable.append(c);
            } else {
                // Обрабатываем накопленное число
                if (number.length() > 0) {
                    output.add(number.toString());
                    number.setLength(0);
                }

                // Обрабатываем накопленную переменную или функцию
                if (variable.length() > 0) {
                    String token = variable.toString();
                    if (functions.containsKey(token)) {
                        stack.push(token);
                    } else {
                        output.add(token);
                    }
                    variable.setLength(0);
                }

                if (c == '(') {
                    stack.push(String.valueOf(c));
                } else if (c == ')') {
                    // Выталкиваем операторы до открывающей скобки
                    while (!stack.isEmpty() && !stack.peek().equals("(")) {
                        output.add(stack.pop());
                    }
                    if (stack.isEmpty()) {
                        throw new IllegalArgumentException("Несбалансированные скобки");
                    }
                    stack.pop(); // Удаляем '('

                    // Если на вершине стека функция, добавляем ее в выход
                    if (!stack.isEmpty() && functions.containsKey(stack.peek())) {
                        output.add(stack.pop());
                    }
                } else if (isOperator(String.valueOf(c))) {
                    String operator = String.valueOf(c);
                    // Обрабатываем унарный минус
                    if (operator.equals("-") && (output.isEmpty() ||
                            (output.size() > 0 && isOperator(output.get(output.size() - 1)) ||
                                    output.get(output.size() - 1).equals("(")))) {
                        output.add("0"); // Добавляем ноль для унарного минуса
                    }

                    while (!stack.isEmpty() && isOperator(stack.peek()) &&
                            getPrecedence(stack.peek()) >= getPrecedence(operator)) {
                        output.add(stack.pop());
                    }
                    stack.push(operator);
                }
            }
        }

        // Обрабатываем оставшиеся токены
        if (number.length() > 0) {
            output.add(number.toString());
        }
        if (variable.length() > 0) {
            String token = variable.toString();
            if (functions.containsKey(token)) {
                stack.push(token);
            } else {
                output.add(token);
            }
        }

        // Выталкиваем оставшиеся операторы из стека
        while (!stack.isEmpty()) {
            String token = stack.pop();
            if (token.equals("(")) {
                throw new IllegalArgumentException("Несбалансированные скобки");
            }
            output.add(token);
        }

        return output;
    }

    /**
     * Вычисляет значение выражения в обратной польской нотации (RPN).
     * @param rpn список токенов в RPN
     * @return результат вычисления
     * @throws IllegalArgumentException если выражение некорректно или содержит ошибки (например, деление на ноль)
     */
    private double evaluateRPN(List<String> rpn) {
        Stack<Double> stack = new Stack<>();

        for (String token : rpn) {
            if (isNumeric(token)) {
                stack.push(Double.parseDouble(token));
            } else if (variables.containsKey(token)) {
                stack.push(variables.get(token));
            } else if (functions.containsKey(token)) {
                if (stack.isEmpty()) throw new IllegalArgumentException("Недостаточно операндов для функции " + token);
                double arg = stack.pop();
                double result = functions.get(token).apply(arg);
                // Обрабатываем особые случаи для тригонометрических функций
                if (Double.isNaN(result)) {
                    throw new IllegalArgumentException("Некорректный аргумент для функции " + token);
                }
                stack.push(result);
            } else if (isOperator(token)) {
                if (stack.size() < 2) throw new IllegalArgumentException("Недостаточно операндов для оператора " + token);
                double b = stack.pop();
                double a = stack.pop();
                double result;
                switch (token) {
                    case "+": result = a + b; break;
                    case "-": result = a - b; break;
                    case "*": result = a * b; break;
                    case "/":
                        if (b == 0) throw new IllegalArgumentException("Деление на ноль");
                        result = a / b;
                        break;
                    default: throw new IllegalArgumentException("Неизвестный оператор: " + token);
                }
                if (Double.isNaN(result) || Double.isInfinite(result)) {
                    throw new IllegalArgumentException("Некорректный результат операции");
                }
                stack.push(result);
            } else {
                throw new IllegalArgumentException("Некорректный токен: " + token);
            }
        }

        if (stack.size() != 1) throw new IllegalArgumentException("Некорректное выражение");
        return stack.pop();
    }

    /**
     * Проверяет, является ли строка числом.
     * @param str строка для проверки
     * @return true, если строка является числом, иначе false
     */
    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Проверяет, является ли строка оператором (+, -, *, /).
     * @param str строка для проверки
     * @return true, если строка является оператором, иначе false
     */
    private boolean isOperator(String str) {
        return str.equals("+") || str.equals("-") || str.equals("*") || str.equals("/");
    }

    /**
     * Возвращает приоритет оператора.
     * @param operator оператор для проверки
     * @return приоритет оператора (1 для +, -, 2 для *, /, 0 для остальных)
     */
    private int getPrecedence(String operator) {
        switch (operator) {
            case "+":
            case "-": return 1;
            case "*":
            case "/": return 2;
            default: return 0;
        }
    }
}