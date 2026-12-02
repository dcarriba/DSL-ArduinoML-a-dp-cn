lcd "screen" bus BUS1
sensor "button" onPin 12
analogSensor "temperature" onPin A4 scale 0.48828125 offset 0
actuator "red" pin 10
actuator "dim" pin 11

state "idle" means "screen" displays "button := ", button and "screen" line 1 displays "temp := ", temperature, " deg"
state "lit" means red becomes high and dim becomes 200 and "screen" displays "red light := ", red and "screen" line 1 displays "dim := ", dim

initial idle

from idle to lit when button becomes high
from lit to idle when button becomes high

export "LCD Display"
