lcd "screen" bus BUS2
sensor "button" onPin 9
analogSensor "temperature" onPin A4
actuator "red" pin 6
actuator "dim" pin 3

state "idle" means "screen" displays "button := ", button and "screen" line 1 displays "temp := ", temperature, " deg"
state "lit" means red becomes high and dim becomes 200 and "screen" displays "red light := ", red and "screen" line 1 displays "dim := ", dim

initial idle

from idle to lit when button becomes high
from lit to idle when button becomes high

export "LCD Display"
