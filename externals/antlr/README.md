# ArduinoML ANTLR4 implementation

  * Author: [Sebastien Mosser](mailto?mosser@i3s.unice.fr)
  * Version: 1.0

This is a quick and dirty implementation of the ArduinoML kernel, using the Java language.

## Organization

  * The `pom.xml` file models the directory as a Maven project. It triggers the ANTLR4 code generation plugin during 
    the build phase to generate the Java code associated to the grammar. It also make possible to run the compiler
    from the command line
  * The `src/main/antlr4` directory contains the grammar (using java convention to implement packages as directories)
  * The `src/main/java` directory contains the compiler code


## Running the example

We consider here that the current directory is the `antlr` directory. 

  1. Make sure the ArduinoML JVM kernel is installed in your local maven repository
    * `cd ../../kernels/jvm; mvn clean install`
  2. Then, compile the ANTLR code
    * `mvn clean package`
  3. Run the compiler using the `exec` plugin:
    * `mvn exec:java -Dexec.args="src/main/resources/red_button.arduinoml"`
    
## Scenarios

All in `src/main/resources/`, run with `mvn exec:java -Dexec.args="src/main/resources/<file>"`:

| File | Content |
|---|---|
| `very_simple_alarm.arduinoml` | button pushed -> LED and buzzer on; released -> off |
| `dual_check_alarm.arduinoml` | buzzer on iff both buttons are pushed (`and`), off when one is released (`or`) |
| `state_based_alarm.arduinoml` | each push toggles the LED |
| `multi_state_alarm.arduinoml` | push cycles idle -> buzz -> light -> idle |
| `red_button.arduinoml` | each push toggles the LED, with states declared in reverse order |
| `fire_detection.arduinoml` | scaled analog temperature thresholds and a digital button condition |
| `dimmer.arduinoml` | PWM output set to a constant or followed from an analog sensor |
| `lcd_display.arduinoml` | LCD lines combine text with sensor and actuator values |

## Logical conditions

A transition is guarded by a condition built from digital sensor values or analog thresholds:

```
brick      ::= "sensor" IDENTIFIER ":" INTEGER
             | "analog" "sensor" IDENTIFIER ":" ANALOG_PIN
               ["scale" number "offset" number]
             | "actuator" IDENTIFIER ":" INTEGER
             | "lcd" IDENTIFIER ":" BUS
action     ::= IDENTIFIER "<=" ("HIGH" | "LOW" | INTEGER | IDENTIFIER)
             | IDENTIFIER "displays" [displayLine] message [displayLine]
displayLine::= "on" "line" INTEGER
message    ::= messagePart ("+" messagePart)*
messagePart::= STRING | IDENTIFIER
transition ::= condition "=>" IDENTIFIER
condition  ::= "(" condition ")"
             | "not" condition
             | condition "and" condition
             | condition "or" condition
             | IDENTIFIER "is" ("HIGH" | "LOW")
             | IDENTIFIER comparator number
comparator ::= "<" | "<=" | ">" | ">=" | "==" | "!="
number     ::= INTEGER | DECIMAL
```

`ANALOG_PIN` is `A0` through `A5`; `BUS` is `BUS1` through `BUS3`. Analog sensor scale and offset default to `1.0` and `0.0`. Display lines are zero-based and default to line 0.
Precedence is `not` > `and` > `or` (in ANTLR 4, earlier alternatives of a left-recursive rule bind tighter),
so `a is HIGH and b is HIGH or c is HIGH` means `(a AND b) OR c`.
`ModelBuilder.toCondition` turns the parse tree into the kernel condition tree
(`SensorCondition`, `ThresholdCondition`, `BinaryCondition`, `NotCondition`), which `ToWiring` generates as a fully parenthesised C expression.
All literal keywords above are reserved and cannot be used as names.

## Code Description

### The G4 Grammar

The grammar `ArduinoML.g4` defines two elements:

  1. _Lexer_ rules that translates a stream of characters into legible tokens;
  2. _Parser_ rules that translates a stream of tokens into abstract syntax tree nodes.

In addition to these elements, we define at the end of the grammar some helper rules that will skip whitespaces or comments and give name such as `LOWERCASE` to regular expressions used elsewhere in the grammar.


### Implementing a Listener

Based on the grammar, ANTLR build an _Abstract Syntax Tree_ (AST) associated to the grammar. We need to translate this AST into the semantic model associated to the ArduinoML case study (basically, Java classes defined in the `kernel` module).

To perform such a classical task, ANTLR provides a listener-based mechanism. Using this mechanism, you delegate the traversal of the AST and simply register methods that react when entering or exiting nodes of the AST. This is the opposite of a classical visitor, where you control the visiting process. One can ask ANTLR to generate a visitor using a special compilation argument, but for the sake of the example we consider here the usage of the listener approach.

### Executing the compilation process

Running the compiler is quite straightforward (`Main.java`).

First, we obtain a `CharStream` from the file to be used as input by the compiler (method `getCharStream`). Then, we run the compiler on this char stream to obtain an instance of `App` (method `buildModel`), the representation defined by the kernel to model an ArduinoML application. Finally, we trigger a visit of this model to generate the code to be executed on the Arduino board.

### Importing in IntelliJ

For the IntelliJ IDE, do not forget to right-click on the `antlr4` directory inside the `target` one (obtained after running the ANTLR tool on the g4 grammar) ans select _"mark directory as generated source root"_. It will allow IntelliJ to deal with the generated source easily.

