import java.io.File;
import java.io.IOException;
import java.util.Scanner;

public class NumberToTextConverter {

    static int MAX_DIGITS = 12;
    static char DECIMAL_SEPARATOR = '.';

    static String MINUS_WORD = "минус";
    static String ZERO_WORD = "нөл";
    static String POINT_WORD = "үтүр";
    static String HUNDRED_WORD = "жүз";

    static String[] DIGITS = {
            "", "бир", "эки", "үч", "төрт",
            "беш", "алты", "жети", "сегиз", "тогуз"
    };

    static String[] TEENS = {
            "он", "он бир", "он эки", "он үч",
            "он төрт", "он беш", "он алты",
            "он жети", "он сегиз", "он тогуз"
    };

    static String[] TENS = {
            "", "", "жыйырма", "отуз", "кырк",
            "элүү", "алтымыш", "жетимиш", "сексен", "токсон"
    };

    static String[] SCALES = {
            "", "миң", "миллион", "миллиард"
    };



    public static void main(String[] args) {

        for (int i = 1; i <= 15; i++) {

            String testNumber = String.format("%02d", i);
            String inputName = "tests/test" + testNumber + "_input.txt";
            String outputName = "tests/test" + testNumber + "_output.txt";

            File inputFile = new File(inputName);
            File outputFile = new File(outputName);

            try (Scanner reader = new Scanner(inputFile, java.nio.charset.StandardCharsets.UTF_8);
                 java.io.PrintWriter writer = new java.io.PrintWriter(outputFile, java.nio.charset.StandardCharsets.UTF_8)) {

                while (reader.hasNextLine()) {

                    String line = reader.nextLine().trim();

                    if (line.isEmpty()) {
                        continue;
                    }

                    writer.println(processLine(line));
                }

                System.out.println("Test " + testNumber + " done: " + outputName);

            } catch (IOException e) {
                System.out.println("File not found: " + inputName);
            }
        }
    }


    // Обработка одной строки

    static String processLine(String line) {

        if (containsWhitespace(line)) {
            return convertMixedLine(line);
        }

        if (!isNumericToken(line)) {
            return "КАТА: туура эмес сан: " + line;
        }

        return convertNumericToken(line);
    }

    // Обработка строки с несколькими словами

    static String convertMixedLine(String line) {

        String result = "";

        String[] tokens = line.split("\\s+");

        for (int i = 0; i < tokens.length; i++) {
            result = result + convertToken(tokens[i]) + " ";
        }

        return normalizeSpaces(result);
    }

    static String convertToken(String token) {

        if (isNumericToken(token)) {
            return convertNumericToken(token);
        }

        return token;
    }

    // Проверка числа

    static boolean isNumericToken(String token) {

        if (isValidNumber(token)) {
            return true;
        }

        if (isValidDecimal(token)) {
            return true;
        }

        return false;
    }

    static boolean isValidNumber(String token) {

        if (isIntegerFormat(token) && isInRange(token)) {
            return true;
        }

        return false;
    }

    static boolean isValidDecimal(String token) {

        if (isDecimalFormat(token) && isInRange(wholePart(token))) {
            return true;
        }

        return false;
    }

    // Проверка целого числа

    static boolean isIntegerFormat(String token) {

        return isDigitsOnly(withoutSign(token));
    }

    // Проверка десятичной дроби

    static boolean isDecimalFormat(String token) {

        String unsigned = withoutSign(token);

        int separatorIndex = unsigned.indexOf(DECIMAL_SEPARATOR);

        if (separatorIndex <= 0) {
            return false;
        }

        String whole = unsigned.substring(0, separatorIndex);
        String fraction = unsigned.substring(separatorIndex + 1);

        if (isDigitsOnly(whole) && isDigitsOnly(fraction)) {
            return true;
        }

        return false;
    }

    // Проверка количества цифр

    static boolean isInRange(String token) {

        String digits = withoutSign(token);

        digits = stripLeadingZeros(digits);

        return digits.length() <= MAX_DIGITS;
    }

    // Проверка, что строка содержит только цифры

    static boolean isDigitsOnly(String text) {

        if (text.isEmpty()) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {

            if (text.charAt(i) < '0' || text.charAt(i) > '9') {
                return false;
            }
        }

        return true;
    }

    // Проверка пробелов

    static boolean containsWhitespace(String text) {

        return text.matches(".*\\s.*");
    }

    // Работа со знаком

    static boolean isNegative(String token) {

        return token.startsWith("-");
    }

    static String withoutSign(String token) {

        if (isNegative(token)) {
            return token.substring(1);
        }

        return token;
    }

    // Получение целой и дробной частей

    static String wholePart(String decimal) {

        int index = decimal.indexOf(DECIMAL_SEPARATOR);

        return decimal.substring(0, index);
    }

    static String fractionPart(String decimal) {

        int index = decimal.indexOf(DECIMAL_SEPARATOR);

        return decimal.substring(index + 1);
    }

    // Удаление нулей в начале числа

    static String stripLeadingZeros(String digits) {

        int i = 0;

        while (i < digits.length() && digits.charAt(i) == '0') {
            i++;
        }

        return digits.substring(i);
    }

    // Конвертация числа

    static String convertNumericToken(String token) {

        if (isDecimalFormat(token)) {
            return convertDecimal(token);
        }

        return convertNumberToWords(Long.parseLong(token));
    }

    // Конвертация десятичной дроби

    static String convertDecimal(String decimal) {

        String sign = "";

        if (isNegative(decimal)) {
            sign = MINUS_WORD + " ";
        }

        String unsigned = withoutSign(decimal);

        long whole = Long.parseLong(wholePart(unsigned));

        return sign + convertNumberToWords(whole) + " "
                + POINT_WORD + " "
                + convertFractionDigits(fractionPart(unsigned));
    }

    // Конвертация цифр после точки

    static String convertFractionDigits(String digits) {

        String result = "";

        for (int i = 0; i < digits.length(); i++) {

            int digit = digits.charAt(i) - '0';

            if (digit == 0) {
                result = result + ZERO_WORD + " ";
            } else {
                result = result + convertDigit(digit) + " ";
            }
        }

        return normalizeSpaces(result);
    }

    // Конвертация целого числа

    static String convertNumberToWords(long number) {

        if (number == 0) {
            return ZERO_WORD;
        }

        if (number < 0) {
            return MINUS_WORD + " " + convertPositive(-number);
        }

        return convertPositive(number);
    }

    // Разбиение числа на группы по три цифры

    static String convertPositive(long number) {

        String result = "";

        int scaleIndex = 0;

        while (number > 0) {

            int group = (int) (number % 1000);

            if (group > 0) {

                String words = convertBelowThousand(group);

                if (scaleIndex == 1 && group == 1) {
                    words = "";
                }

                result = words + " "
                        + getScaleName(scaleIndex) + " "
                        + result;
            }

            number = number / 1000;

            scaleIndex++;
        }

        return normalizeSpaces(result);
    }

    // Конвертация чисел от 1 до 999

    static String convertBelowThousand(int number) {

        String hundreds = convertHundreds(number / 100);

        String rest = convertBelowHundred(number % 100);

        return normalizeSpaces(hundreds + " " + rest);
    }

    // Конвертация сотен

    static String convertHundreds(int hundredsDigit) {

        if (hundredsDigit == 0) {
            return "";
        }

        if (hundredsDigit == 1) {
            return HUNDRED_WORD;
        }

        return convertDigit(hundredsDigit) + " " + HUNDRED_WORD;
    }

    // Конвертация чисел от 0 до 99

    static String convertBelowHundred(int number) {

        if (number < 10) {
            return convertDigit(number);
        }

        if (number < 20) {
            return convertTeens(number);
        }

        String tens = convertTens(number / 10);

        String unit = convertDigit(number % 10);

        if (unit.isEmpty()) {
            return tens;
        }

        return tens + " " + unit;
    }


    // Десятки

    static String convertTens(int tensDigit) {

        return TENS[tensDigit];
    }

    // Числа от 10 до 19

    static String convertTeens(int number) {

        return TEENS[number - 10];
    }

    // Цифры от 0 до 9

    static String convertDigit(int digit) {

        return DIGITS[digit];
    }

    // Названия разрядов

    static String getScaleName(int index) {

        return SCALES[index];
    }

    // Удаление лишних пробелов

    static String normalizeSpaces(String text) {

        return text.trim().replaceAll(" +", " ");
    }
}