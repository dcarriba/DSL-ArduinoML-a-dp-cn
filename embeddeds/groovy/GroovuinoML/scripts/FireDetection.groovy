analogSensor "temperature" onPin A4 scale 0.48828125 offset 0
sensor "button" onPin 9
actuator "buzzer" pin 10

state "normal" means buzzer becomes low
state "alarm" means buzzer becomes high

initial normal

from normal to alarm when temperature isAbove 57
from alarm to normal when temperature isAtMost 55 and button becomes high

export "Fire Detection"
