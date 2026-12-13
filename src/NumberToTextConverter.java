import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;



public class NumberToTextConverter {

    private static final int MAX_INTEGER_DIGITS = 12;
    private static final int MAX_FRACTION_DIGITS = 9;

    // Digits 0..9
    private static final String[] DIGITS = {
            "нөл", "бир", "эки", "үч", "төрт", "беш", "алты", "жети", "сегиз", "тогуз"
    };

    // Tens 10, 20, ... 90 (index = tens digit). Kyrgyz has no irregular teens:
    // 11 is simply "он бир" (ten + one), so there is no TEENS array.
    private static final String[] TENS = {
            "", "он", "жыйырма", "отуз", "кырк", "элүү", "алтымыш", "жетимиш", "сексен", "токсон"
    };

    // Scale words for groups of three digits
    private static final String[] SCALES = {"", "миң", "миллион", "миллиард"};

    // Denominators of decimal fractions in the ablative case ("-дан/-ден/-дон/-дөн").
    // Index = number of digits after the decimal separator: 0.5 -> "ондон беш" (five tenths)
    private static final String[] DENOMINATORS = {
            "", "ондон", "жүздөн", "миңден", "он миңден", "жүз миңден",
            "миллиондон", "он миллиондон", "жүз миллиондон", "миллиарддан"
    };

    public static void main(String[] args) throws Exception {
        for (int i = 1; i <= 15; i++) {
            String num = String.format("%02d", i); // превращает 1 в "01", 2 в "02" и т.д.
            String inputName = "tests/test" + num + "_input.txt";
            String outputName = "tests/test" + num + "_output.txt";

            Scanner in = new Scanner(new File(inputName), "UTF-8");
            PrintWriter out = new PrintWriter(outputName, "UTF-8");

            while (in.hasNextLine()) {
                out.println(processLine(in.nextLine()));
            }

            in.close();
            out.close();
        }
        System.out.println("Готово! Обработаны файлы с 01 по 15.");
    }

    // ---------- line and token level ----------

    static String processLine(String line) {
        line = removeBom(line);
        if (line.trim().isEmpty()) {
            return line;
        }
        return convertMixedLine(line);
    }

    // A file saved by some editors starts with an invisible BOM character
    static String removeBom(String line) {
        if (line.length() > 0 && line.charAt(0) == '\uFEFF') {
            return line.substring(1);
        }
        return line;
    }

    // Walks through the line, converts numeric tokens and keeps all other text and spaces as they are
    static String convertMixedLine(String line) {
        StringBuilder result = new StringBuilder();
        StringBuilder token = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ' ' || c == '\t') {
                flushToken(result, token);
                result.append(c);
            } else {
                token.append(c);
            }
        }
        flushToken(result, token);
        return result.toString();
    }

    static void flushToken(StringBuilder result, StringBuilder token) {
        if (token.length() == 0) {
            return;
        }
        String word = token.toString();
        if (isNumericToken(word)) {
            result.append(convertNumericToken(word));
        } else {
            result.append(word);
        }
        token.setLength(0);
    }

    // ---------- validation ----------

    static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    static boolean isSeparator(char c) {
        return c == '.' || c == ',';
    }

    // Format: optional '-', digits, optionally one separator and at least one more digit
    static boolean isNumericToken(String token) {
        int i = 0;
        if (token.length() > 0 && token.charAt(0) == '-') {
            i = 1;
        }
        int start = i;
        while (i < token.length() && isDigit(token.charAt(i))) {
            i++;
        }
        if (i == start) {
            return false; // no digits before the separator
        }
        if (i == token.length()) {
            return true; // integer
        }
        if (!isSeparator(token.charAt(i))) {
            return false;
        }
        i++;
        int fractionStart = i;
        while (i < token.length() && isDigit(token.charAt(i))) {
            i++;
        }
        return i > fractionStart && i == token.length();
    }

    static int findSeparator(String body) {
        for (int i = 0; i < body.length(); i++) {
            if (isSeparator(body.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    static String removeLeadingZeros(String digits) {
        int i = 0;
        while (i < digits.length() - 1 && digits.charAt(i) == '0') {
            i++;
        }
        return digits.substring(i);
    }

    // ---------- conversion ----------

    static String convertNumericToken(String token) {
        boolean negative = token.charAt(0) == '-';
        String body = negative ? token.substring(1) : token;

        int separator = findSeparator(body);
        String whole = separator < 0 ? body : body.substring(0, separator);
        String fraction = separator < 0 ? "" : body.substring(separator + 1);

        whole = removeLeadingZeros(whole);
        if (whole.length() > MAX_INTEGER_DIGITS) {
            return "[ERROR: integer part has more than " + MAX_INTEGER_DIGITS + " digits]";
        }
        if (fraction.length() > MAX_FRACTION_DIGITS) {
            return "[ERROR: fractional part has more than " + MAX_FRACTION_DIGITS + " digits]";
        }

        String words = convertNumberToWords(Long.parseLong(whole));
        if (separator >= 0) {
            words = words + " бүтүн " + convertFraction(fraction);
        }
        return negative ? "минус " + words : words;
    }

    // The fraction is read as one number over a power of ten:
    // 0.14 -> "жүздөн он төрт" (fourteen hundredths), 0.05 -> "жүздөн беш"
    static String convertFraction(String fraction) {
        long numerator = Long.parseLong(fraction);
        return DENOMINATORS[fraction.length()] + " " + convertNumberToWords(numerator);
    }

    static String convertNumberToWords(long number) {
        if (number == 0) {
            return DIGITS[0];
        }
        return convertPositive(number);
    }

    // Base-1000 decomposition: the number is split into groups of three digits
    static String convertPositive(long number) {
        StringBuilder result = new StringBuilder();
        int scaleIndex = 0;

        while (number > 0) {
            int group = (int) (number % 1000);
            if (group > 0) {
                result.insert(0, convertGroup(group, scaleIndex) + " ");
            }
            number /= 1000;
            scaleIndex++;
        }
        return result.toString().trim();
    }

    // "миң" and "жүз" stand without "бир" (1000 = "миң", 1001 = "миң бир"),
    // but "миллион" and "миллиард" need it ("бир миллион")
    static String convertGroup(int group, int scaleIndex) {
        if (scaleIndex == 0) {
            return convertBelowThousand(group);
        }
        if (group == 1 && scaleIndex == 1) {
            return SCALES[1];
        }
        return convertBelowThousand(group) + " " + SCALES[scaleIndex];
    }

    static String convertBelowThousand(int number) {
        int hundreds = number / 100;
        int rest = number % 100;
        StringBuilder result = new StringBuilder();

        if (hundreds == 1) {
            result.append("жүз");
        } else if (hundreds > 1) {
            result.append(DIGITS[hundreds]).append(" жүз");
        }
        if (rest > 0) {
            if (result.length() > 0) {
                result.append(" ");
            }
            result.append(convertBelowHundred(rest));
        }
        return result.toString();
    }

    // Tens and units are separated by a space, no hyphen: 21 -> "жыйырма бир"
    static String convertBelowHundred(int number) {
        int tens = number / 10;
        int unit = number % 10;

        if (tens == 0) {
            return DIGITS[unit];
        }
        if (unit == 0) {
            return TENS[tens];
        }
        return TENS[tens] + " " + DIGITS[unit];
    }
}