# ArduinoML : Lab 1 DSL

Lab 1 for the course DSL at Université Côte d'Azur

This repository is a fork of https://github.com/mosser/ArduinoML-kernel

## Authors

- Luca ALECU
- Bence DI PLACIDO
- Daniel CARRIBA NOSRATI

## Repository Organization

  * `docs` contains the documentation that exists on ArduinoML (basically a description of the kernel)
  * `kernels` contains models and implementations of the abstract syntax of the language.
  * `embeddeds` defines several alternative implementations of ArduinoML, embedded in host languages 
  * `externals` defines several alternative implenentations of ArduinoML, as external langauges.

## Lab 1 : what we implemented

We implemented one language with two front-ends that share the same JVM kernel:

| Part | Location | Role |
|---|---|---|
| Kernel | `kernels/jvm` | domain model (abstract syntax) and code generator `ToWiring` (Arduino C++) |
| Kernel UML | `kernels/uml/ArduinoML-kernel.puml` (+ `.png` / `.svg`) | class diagram of the kernel |
| External DSL | `externals/antlr` | ANTLR 4 grammar, `ModelBuilder` builds the kernel model |
| Embedded DSL | `embeddeds/groovy/GroovuinoML` | Groovy DSL, `GroovuinoMLModel` builds the kernel model |

The other implementations of the zoo (Langium, Scala, Java embedded, ...) were not updated and may no longer compile.

Features on top of the original ArduinoML (the 4 basic scenarios):

  * **Logical conditions**: transitions are guarded by a condition tree with AND, OR, NOT (and parentheses in ANTLR).
    Precedence is NOT > AND > OR.
  * **Several transitions per state**: they are tested in declaration order, the first true one wins.
  * **Analog bricks**: analog sensors on `A0`-`A5` with an optional linear conversion (`value = raw * scale + offset`),
    threshold conditions (`<`, `<=`, `>`, `>=`, `==`, `!=`), analog actions on actuators (`analogWrite`, PWM pins 3, 5, 6, 9, 10, 11)
    with a constant (0-255) or the value of an analog sensor.
  * **LCD screen** (16x2) plugged on a bus (`BUS1`, `BUS2`, `BUS3`): a state can display a message made of
    constant text and brick values (digital: `ON`/`OFF`, analog sensor: converted value, actuator: last value written) on line 0 or 1.

### Kernel (`kernels/jvm`)

  * Structural: `Brick` -> `SinglePinBrick` (`Sensor` -> `DigitalSensor`, `AnalogSensor`; `Actuator`) and `BusBrick` -> `LCD`; enums `Bus`, `SIGNAL`.
  * Behavioral: `State` (actions + ordered transitions), `SignalTransition` (condition) and `TimeTransition`;
    actions `DigitalAction`, `AnalogAction` (`ConstantValue` / `SensorValue`), `DisplayAction` (`TextPart` / `BrickValuePart`);
    conditions `SensorCondition`, `ThresholdCondition`, `BinaryCondition` (`AND` / `OR`), `NotCondition`.
  * Generator: `ToWiring` (visitor). Digital sensors used in a transition are debounced, analog sensors are not.
    LCD lines are padded with spaces instead of being cleared, to avoid flickering.

### External DSL: ANTLR (`externals/antlr`)

```
application fireDetection

analog sensor temperature: A4 scale 0.48828125 offset 0
sensor button: 12
actuator buzzer: 10
lcd screen: BUS1

-> normal {
    buzzer <= LOW
    screen displays "temp := " + temperature + " deg" on line 0
    temperature > 57 => alarm
}

alarm {
    buzzer <= HIGH
    temperature <= 55 and button is HIGH => normal
}
```

  * Actions: `led <= HIGH|LOW`, `led <= 128`, `led <= temperature`, `screen displays "text" + brick [on line N]`.
  * Conditions: `button is HIGH`, `temperature > 57`, combined with `and`, `or`, `not`, `( )`.
  * Names are lowercase letters only (at least 2 characters), keywords (`on`, `line`, `lcd`, ...) are reserved.
  * Scenarios in `src/main/resources`: `very_simple_alarm`, `dual_check_alarm`, `state_based_alarm`, `multi_state_alarm`,
    `red_button`, `fire_detection`, `dimmer`, `lcd_display` (and `syntax_error` to show a parsing error).

### Embedded DSL: Groovy (`embeddeds/groovy/GroovuinoML`)

```Groovy
analogSensor "temperature" onPin A4 scale 0.48828125 offset 0
sensor "button" onPin 12
actuator "buzzer" pin 10
lcd "screen" bus BUS1

state "normal" means buzzer becomes low and "screen" displays "temp := ", temperature, " deg"
state "alarm" means buzzer becomes high

initial normal

from normal to alarm when temperature isAbove 57
from alarm to normal when temperature isAtMost 55 and button becomes high

export "Fire Detection"
```

  * Actions: `becomes high|low`, `becomes 128`, `becomes temperature`, `displays "text", brick` and `line 1 displays ...`
    (a quoted string is text, an unquoted brick is a value).
  * Conditions: `becomes high|low`, `isAbove`, `isAtLeast`, `isBelow`, `isAtMost`, `isEqualTo`, `isNot`,
    chained with `and` / `or`; `not(sensor) becomes high` for digital sensors.
  * Scenarios in `scripts/`: `VerySimpleAlarm`, `DualCheckAlarm`, `StateBasedAlarm`, `MultiStateAlarm`,
    `FireDetection`, `Dimmer`, `LcdDisplay` (plus the original `Switch2`, `SwitchTemporal`).

### Known limitations

  * No model validation (unknown names, pin conflicts, value ranges): an invalid model may crash the generator.
  * The code generated for `TimeTransition` (Groovy `after`) does not compile (`SwitchTemporal.groovy`).

## Testing from the command line

Requirements: Maven 3, a JDK for the kernel and ANTLR (any recent version), and **JDK 8** for Groovy
(Groovy 2.3 and `groovy-eclipse-compiler` do not build on newer JDKs). On macOS, `/usr/libexec/java_home -v 1.8` finds an installed JDK 8.

All commands are run from the repository root. The generated Arduino code is printed on the standard output.

1. Install the kernel in the local Maven repository (needed by both DSLs, redo it after each kernel change):

```bash
(cd kernels/jvm && mvn clean install)
```

2. ANTLR: build, then run a scenario:

```bash
(cd externals/antlr && mvn clean install)
```

```bash
(cd externals/antlr && mvn -q exec:java -Dexec.args="src/main/resources/fire_detection.arduinoml")
```

3. Groovy: build the executable jar with JDK 8, then run a script with JDK 8:

```bash
(cd embeddeds/groovy/GroovuinoML && JAVA_HOME=$(/usr/libexec/java_home -v 1.8) mvn clean install assembly:single)
```

```bash
(cd embeddeds/groovy/GroovuinoML && $(/usr/libexec/java_home -v 1.8)/bin/java -jar target/dsl-groovy-1.0-jar-with-dependencies.jar scripts/FireDetection.groovy)
```

Replace the file name to run another scenario. Running the same scenario in both DSLs gives the same `loop()`.

4. Upload to the board: paste the generated code into a sketch in the Arduino IDE, select **Tools → Board → Arduino Uno**, then compile and upload.
   Scenarios with an LCD (`lcd_display`, `LcdDisplay`) need the **LiquidCrystal** library (by Arduino).
   If the IDE reports `LiquidCrystal.h: No such file or directory`, install it with **Tools → Manage Libraries…**,
   search for `LiquidCrystal` and install the one by Arduino (not "LiquidCrystal I2C"), or with `arduino-cli lib install LiquidCrystal`.

### IntelliJ run configurations

The run configurations for all of these commands are in `.run/` (folders ANTLR, Groovy and Kernel).

  * The ANTLR and Kernel configurations use the project's default JDK.
  * Only the Groovy configurations (scenarios and build) run on **JDK 8**, with the path
    `/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home` (Zulu 8). On another machine, change it to your own JDK 8.

