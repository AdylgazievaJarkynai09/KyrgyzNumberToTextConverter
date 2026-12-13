# Project: Number to Text Converter (Kyrgyz)

![Converter Image](image.png)

## Prepared By

**Adylgazieva Jarkynai**
**Group:** SCA-25B

---

## Contents

- [Presentation](#presentation-link)
- [Video](#video-link)
- [Description](#description)
- [Algorithms](#algorithms)
- [Kyrgyz Grammar Rules](#kyrgyz-grammar-rules)
- [Screenshots](#screenshots)
- [Tests](#tests)
- [Conclusion](#conclusion)

---

### Presentation Link

Click [here](https://drive.google.com/file/d/1-XLCyypwGd7MWYWbE5d4g9oqP8deksRN/view?usp=sharing) to open my presentation.

### Video Link

Click [here](https://youtu.be/e4SSOL-f10A?si=xguh74opcbh9H8lF) to watch the demo video.

---

## Description

This **project** is about converting numbers to **Kyrgyz** words.

This program is written in **Java**.

The **NumberToTextConverter** is a console application that reads numeric values from an input file and writes their Kyrgyz word representation to an output file. The main goal of the project is to demonstrate how strings, characters, loops, arrays, and file input/output work together in a real Java program.

The program supports the following types of input:

- positive integers, including zero
- negative integers with the `минус` prefix
- decimal fractions such as `42.5` (a comma, as in `42,5`, is also accepted)
- mixed lines that contain both ordinary words and numbers, for example `I have 42 apples`
- numbers with leading zeros such as `007` or `000123`
- integers up to twelve digits, which covers the `миллиард` (billion) scale
- decimal fractions with up to nine digits after the separator

A few examples of how the program works:

```text
Input:  123
Output: жүз жыйырма үч

Input:  -3.14
Output: минус үч бүтүн жүздөн он төрт

Input:  I have 42.5 apples and -3 oranges
Output: I have кырк эки бүтүн ондон беш apples and минус үч oranges
```

### Design

The whole program is contained in one class called `NumberToTextConverter`. It is built as a pipeline of small static methods, where each method is responsible for exactly one step of the conversion. This makes the code easier to read, test, and extend.

The general flow of the program looks like this:

```text
input.txt → main() → processLine() → convertMixedLine() / convertNumericToken()
                                                  │
                                       convertNumberToWords() → convertPositive() → convertGroup()
                                                  │
                                       convertBelowThousand() → convertBelowHundred()
                                                  │
                                              output.txt
```

The class uses four lookup arrays to map numbers to Kyrgyz words:

- `DIGITS` stores words for digits from zero to nine (`нөл`, `бир`, `эки`, ...)
- `TENS` stores words for tens such as `он`, `жыйырма`, `отуз`, and so on
- `SCALES` stores the scale names: `миң`, `миллион`, `миллиард`
- `DENOMINATORS` stores the names of decimal denominators (`ондон`, `жүздөн`, `миңден`, ...) used for fractions

The English version had a `TEENS` array for the numbers from ten to nineteen. Kyrgyz does not need it, because these numbers are regular: `он бир` (11) is simply "ten one". Instead, the Kyrgyz version has the `DENOMINATORS` array.

The program does not use collections or external libraries. It relies only on `String`, `char`, arrays, loops, and the `Scanner` and `PrintWriter` classes for file input and output. This keeps the code simple and close to the material covered in the lectures.

**Important:** the files are read and written in **UTF-8**, because Kyrgyz letters such as `ң`, `ө`, and `ү` do not exist in the default encoding of some systems. In IntelliJ IDEA also make sure that the project encoding is UTF-8 (**File → Settings → Editor → File Encodings**).

---

## Algorithms

The core algorithm of the program is based on splitting an integer into groups of three digits. This approach is called base-1000 decomposition. Each group of three digits is converted independently, and then the scale word is attached to it.

```java
while (number > 0) {
    int group = (int) (number % 1000);
    if (group > 0) {
        result.insert(0, convertGroup(group, scaleIndex) + " ");
    }
    number /= 1000;
    scaleIndex++;
}
```

Each group is passed to `convertGroup`, which decides how the scale word is attached. Then `convertBelowThousand` splits the group into hundreds and a remainder below one hundred. The remainder is handled by `convertBelowHundred`, which chooses between the `DIGITS` and `TENS` arrays. If both a ten and a unit are present, they are joined with a space, for example `жыйырма бир` (21).

Decimal numbers are handled separately. The number is split at the decimal separator. The whole part is converted as a regular integer, then the word `бүтүн` ("whole") is added, and the fractional part is read as **one number over a power of ten**. The denominator is chosen by the number of fractional digits. For example, `42.5` becomes `кырк эки бүтүн ондон беш` (forty-two whole, five tenths), and `3.14` becomes `үч бүтүн жүздөн он төрт` (three whole, fourteen hundredths).

Validation of input is performed by `isNumericToken`. This method removes the optional minus sign and checks whether the token has a valid decimal format. After that, `convertNumericToken` verifies that the integer part, after removing leading zeros, has at most twelve digits, and that the fractional part has at most nine digits. If a limit is exceeded, the program does not crash but returns a descriptive error message instead.

This is a piece of code I learned for the first time during the lectures:

```java
char a = 'A';
int value = 65;
System.out.println((int) a);
System.out.println((char) value);
```

The time complexity of integer conversion is **O(d)**, where `d` is the number of digits in the number. The space complexity is **O(1)** extra memory, since the result string grows linearly with the number of digits but no additional data structures are created.

---

## Kyrgyz Grammar Rules

The program follows these rules of Kyrgyz numerals:

| Rule | Example |
|------|---------|
| Tens come before units, separated by a space (no hyphen) | `21` → `жыйырма бир` |
| Numbers from 11 to 19 are regular: `он` + unit | `15` → `он беш` |
| `жүз` (100) and `миң` (1000) stand without `бир` | `100` → `жүз`, `1000` → `миң` |
| `бир` is kept before `миллион` and `миллиард` | `1000000` → `бир миллион` |
| Hundreds are digit + `жүз` | `300` → `үч жүз` |
| A number is read from the largest group to the smallest | `1111` → `миң жүз он бир` |
| A fraction is read as numerator over a power of ten, with the denominator in the ablative case | `0.05` → `нөл бүтүн жүздөн беш` |
| Negative numbers get the prefix `минус` | `-17` → `минус он жети` |

The ablative endings follow vowel harmony: `он` → `ондон`, `жүз` → `жүздөн`, `миң` → `миңден`, `миллион` → `миллиондон`, `миллиард` → `миллиарддан`.

---

## Screenshots

### Screenshot 1 (Example): `input.txt` file:

![Input file](input.png)

This screenshot shows the input file that contains twenty different test cases, starting from simple numbers and ending with edge cases such as leading zeros and the maximum allowed number of digits.

### Screenshot 2: `output.txt` with converted words

![Output file](output.png)

This screenshot shows the output file that is generated automatically by the program after reading the input file. Each line of input corresponds to exactly one line of output.

### Screenshot 3: Project structure in IntelliJ IDEA

![Project structure](structure.png)

This screenshot shows how the project is organized in IntelliJ IDEA. The `input.txt` file is located in the project root, next to the `src` folder, so that the program can find it when it starts.

---

## Tests

The project includes **20 test cases** saved in `input.txt` and `output.txt`. The tests cover both normal cases and edge cases, so that every branch of the conversion logic is checked at least once.

| #  | Input             | Output                                                                                                                              | Type                               |
|----|-------------------|-------------------------------------------------------------------------------------------------------------------------------------|------------------------------------|
| 1  | `0`               | `нөл`                                                                                                                               | Edge: zero                         |
| 2  | `5`               | `беш`                                                                                                                               | Normal: one digit                  |
| 3  | `10`              | `он`                                                                                                                                | Normal: first ten                  |
| 4  | `20`              | `жыйырма`                                                                                                                           | Normal: round ten                  |
| 5  | `21`              | `жыйырма бир`                                                                                                                       | Normal: ten + unit                 |
| 6  | `99`              | `токсон тогуз`                                                                                                                      | Normal: max below 100              |
| 7  | `100`             | `жүз`                                                                                                                               | Edge: exact hundred                |
| 8  | `999`             | `тогуз жүз токсон тогуз`                                                                                                            | Normal: max below 1000             |
| 9  | `1000`            | `миң`                                                                                                                               | Normal: first scale                |
| 10 | `1000000`         | `бир миллион`                                                                                                                       | Normal: million                    |
| 11 | `42.5`            | `кырк эки бүтүн ондон беш`                                                                                                          | Normal: decimal                    |
| 12 | `-17`             | `минус он жети`                                                                                                                     | Edge: negative                     |
| 13 | `-3.14`           | `минус үч бүтүн жүздөн он төрт`                                                                                                     | Edge: negative decimal             |
| 14 | `I have 42 apples`| `I have кырк эки apples`                                                                                                            | Normal: mixed line                 |
| 15 | `007`             | `жети`                                                                                                                              | Edge: leading zeros                |
| 16 | `000123`          | `жүз жыйырма үч`                                                                                                                    | Edge: many leading zeros           |
| 17 | `0000`            | `нөл`                                                                                                                               | Edge: all zeros                    |
| 18 | `0.5`             | `нөл бүтүн ондон беш`                                                                                                               | Edge: zero whole part              |
| 19 | `00.5`            | `нөл бүтүн ондон беш`                                                                                                               | Edge: leading zeros plus decimal   |
| 20 | `999999999999`    | `тогуз жүз токсон тогуз миллиард тогуз жүз токсон тогуз миллион тогуз жүз токсон тогуз миң тогуз жүз токсон тогуз`                  | Edge: max 12 digits                |

Additional checks that are not part of `input.txt`:

| Input          | Output                                                    |
|----------------|-----------------------------------------------------------|
| `1001`         | `миң бир`                                                 |
| `1111`         | `миң жүз он бир`                                          |
| `2000000001`   | `эки миллиард бир`                                        |
| `0.05`         | `нөл бүтүн жүздөн беш`                                    |
| `1.007`        | `бир бүтүн миңден жети`                                   |
| `3,5`          | `үч бүтүн ондон беш`                                      |
| `1234567890123`| `[ERROR: integer part has more than 12 digits]`           |
| `0.1234567891` | `[ERROR: fractional part has more than 9 digits]`         |

Each test can be run separately. To run a specific test, open **Run → Edit Configurations** in IntelliJ IDEA and pass the test file names as program arguments:

```text
tests/test01_input.txt tests/test01_output.txt
```

This makes it easy to verify that the program produces exactly the expected output for every input file.

---

## Conclusion

During this project I learned a lot of new things about Java and about programming in general.

First, I learned how to work with **strings and characters**. Methods such as `charAt`, `toCharArray`, and the `Character` class helped me inspect and modify text. I also learned how ASCII codes work and how to convert between `char` and `int`.

Second, I learned how to **read from and write to files** using `Scanner` and `PrintWriter`. This was the first time I worked with file input and output, and it showed me that a program does not have to rely only on the console. I also learned that text encoding matters: Kyrgyz letters need UTF-8, otherwise the output file contains unreadable symbols.

Third, I learned how to **split a problem into small, single-purpose methods**. Each method does exactly one thing. This made the code much easier to debug, because when something went wrong, I could immediately see which method was responsible.

Fourth, I learned how to handle **edge cases**. Zero, negative numbers, leading zeros, decimals, mixed lines, and maximum-length numbers are all cases that can easily break a naive implementation. Writing tests for each of them helped me make the program more reliable.

Fifth, I learned that **the same algorithm can be adapted to another language** if the grammar rules are separated from the logic. Kyrgyz needed different rules for `бир` before `жүз`, `миң`, and `миллион`, for the absence of hyphens, and for fractions, but the base-1000 decomposition stayed the same.

Finally, I understood why using `long` instead of `int` matters when working with large values. The maximum supported number in this project has twelve digits, which is far beyond the range of `int`.

In the future, this project could be improved in several ways:

- add support for **ordinal numbers** such as `биринчи`, `экинчи`, and `жыйырма үчүнчү`
- add a **currency mode** that outputs `жүз жыйырма үч сом кырк беш тыйын`
- support **other languages** by replacing the word arrays and the grammar rules
- add **JUnit tests** for automated verification of every method
- replace string concatenation with `StringBuilder` in places where performance matters

Overall, this project helped me understand how a relatively simple idea (converting numbers to words) can be implemented in a clean, structured, and testable way.

---

## How to Run

1. Place `input.txt` in the project root, next to the `src` folder. Save it in **UTF-8**.
2. Run `NumberToTextConverter.main()` in IntelliJ IDEA.
3. The program creates `output.txt` in the same folder with the converted results.

Alternatively, pass the file names as program arguments:

```bash
java NumberToTextConverter tests/test01_input.txt tests/test01_output.txt
```
