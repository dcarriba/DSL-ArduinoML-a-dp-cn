lcd "screen" bus BUS1
sensor "button" onPin 12
analogSensor "temperature" onPin A4 scale 0.48828125 offset 0
actuator "red" pin 10
actuator "dim" pin 11

state "temperature" means red becomes low and dim becomes 0 and "screen" displays "temperature" and "screen" line 1 displays temperature, " deg"
state "redOn" means red becomes high and dim becomes 0 and "screen" displays "red light on"
state "dimOn" means red becomes low and dim becomes 200 and "screen" displays "dim light on"

initial temperature

from temperature to redOn when button becomes high
from redOn to dimOn when button becomes high
from dimOn to temperature when button becomes high

export "LCD Display"
