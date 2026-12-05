lcd "screen" bus BUS1
sensor "button" onPin 12
analogSensor "temperature" onPin A4 scale 0.48828125 offset 0
actuator "red" pin 10
actuator "dim" pin 11

state "showTemperature" means red becomes low and dim becomes 0 and "screen" displays "temp := ", temperature, " deg"
state "redOn" means red becomes high and dim becomes 0 and "screen" displays "red light :=", red
state "dimOn" means red becomes low and dim becomes 200 and "screen" displays "dim := ", dim


initial showTemperature

from showTemperature to redOn when button becomes high
from redOn to dimOn when button becomes high
from dimOn to showTemperature when button becomes high

export "LCD Display"
