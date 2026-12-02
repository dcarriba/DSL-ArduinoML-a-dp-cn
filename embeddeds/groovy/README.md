# GroovuinoML 
# ArduinoML implementation using Groovy

This project is a quick and dirty implementation of the ArduinoML language using Groovy as a host language.
(Note: groovy means fashionable and exciting)

## Intentions

  * Have the easiest syntax possible, undestandable by any "domain" person (ie. knows what is a sensor, button...)
  * Mix Java and Groovy code to proove it can be used in a Java based application
  * Use method chaining and Groovy's flexible syntax
  * The code could have been shorter in a single file but it is always better to separate the different key parts of the DSL

## Limitations

  * Code completion will not be supported by default by Eclipse. But it is possible to create the associated DSL Descriptor (https://spring.io/blog/2011/05/09/better-dsl-support-in-groovy-eclipse). The DSLD file that you can find in this project works but is not complete. This is more an example than a perfect implementation.
  * The syntax could be improved by using some meta-programming capabilities of Groovy and redefining some reserved keywords like 
  `is`

## Syntax example

```Groovy
sensor "button" pin 9
actuator "led" pin 12

state "on" means led becomes high
state "off" means led becomes low

initial off

from on to off when button becomes high
from off to on when button becomes high

export "Switch!"
```

## Another example
```Groovy
sensor "button" pin 9
actuator "led1" pin 12
actuator "led2" pin 10
actuator "led3" pin 11

state "on" means led1 becomes high and led3 becomes high
state "off" means led1 becomes low and led2 becomes low and led3 becomes low

initial off

from on to off when button becomes high
from off to on when button becomes high

export "Switch!"
```

## An even better example with latest commit, to allow using "" to access values, making the syntax more homogeneous:
```Groovy
sensor "button" pin 9
actuator "led1" pin 12
actuator "led2" pin 10
actuator "led3" pin 11

state "on" means "led1" becomes "high" and "led3" becomes "high"
state "off" means "led1" becomes "low" and "led2" becomes "low" and "led3" becomes "low"

initial "off"

from "on" to "off" when "button" becomes "high"
from "off" to "on" when "button" becomes "high"

export "Switch!"
```

## Analog bricks, LCD and threshold conditions

```Groovy
analogSensor "temperature" onPin A4 scale 0.48828125 offset 0   // A0..A5, scale/offset optional (value = raw * scale + offset)
lcd "screen" bus BUS1                                           // BUS1, BUS2 or BUS3
sensor "button" onPin 12
actuator "dim" pin 11                                           // PWM pin for analog values

state "idle" means dim becomes 0 and "screen" displays "temp := ", temperature, " deg"
state "lit" means dim becomes temperature and "screen" line 1 displays "dim := ", dim

initial idle

from idle to lit when temperature isAbove 57 or button becomes high
from lit to idle when temperature isAtMost 55 and button becomes high

export "Example"
```

  * `becomes high|low` writes a digital value, `becomes 128` a constant PWM value (0-255), `becomes temperature` follows an analog sensor.
  * `displays` takes a comma separated message: a quoted string is constant text, an unquoted brick (sensor or actuator) shows its value. Lines start at 0 (default).
  * Threshold conditions: `isAbove` (>), `isAtLeast` (>=), `isBelow` (<), `isAtMost` (<=), `isEqualTo` (==), `isNot` (!=). They combine with `becomes` through `and` / `or` (`and` binds tighter).
  * `not(sensor) becomes high` only applies to digital sensors.

## Scenarios

| Script | Behaviour |
|---|---|
| `VerySimpleAlarm.groovy` | the button switches the LED and the buzzer on, releasing it switches them off |
| `DualCheckAlarm.groovy` | the buzzer sounds only while both buttons are pushed |
| `StateBasedAlarm.groovy` | each push toggles the LED |
| `MultiStateAlarm.groovy` | each push cycles buzzer -> LED -> off |
| `FireDetection.groovy` | the buzzer sounds above 57 °C, stops at 55 °C or below once the button is pushed |
| `Dimmer.groovy` | each push cycles off -> constant 128 -> follows the light sensor |
| `LcdDisplay.groovy` | the LCD shows the button and temperature, then the red LED and dim values |

## Requirements

  * The project is delivered as a maven 3 artefact
  * The code relies on the [JVM kernel](https://github.com/mosser/ArduinoML-kernel/tree/master/kernels/jvm) defined in this repository 
    * `mvn install` it before compiling or running this example
  * (The code can be compiled using `mvn clean install`)
  * Or an executable jar can be built using `mvn clean compile assembly:single`
  * Then, to run the Switch example:
    * `java -jar target\dsl-groovy-1.0-jar-with-dependencies.jar scripts\StateBasedAlarm.groovy`
  * ... it is also possible to use the .bat files build.bat and run.bat (Windows)