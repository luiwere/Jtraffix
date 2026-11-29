# jraffic

An adaptive traffic-light simulation for a four-way junction, built with Java 17
and JavaFX. Two single-lane roads cross at the centre of the map. Cars choose a
fixed route (straight, left or right), obey the lights, keep a safe distance and
are coloured by the route they will take.

![jraffic screenshot](docs/screenshot.png)

## Run

Requirements: JDK 17+. The included Maven wrapper downloads Maven and the
JavaFX dependencies on first use.

```bash
./mvnw javafx:run
```

or, if Maven is installed globally:

```bash
mvn javafx:run
```

Run the model tests with:

```bash
./mvnw test
```

## Controls

| Key | Action |
| --- | --- |
| `↑` | Spawn a car approaching from the **South** (driving north) |
| `↓` | Spawn a car approaching from the **North** (driving south) |
| `→` | Spawn a car approaching from the **West** (driving east) |
| `←` | Spawn a car approaching from the **East** (driving west) |
| `R` | Spawn a car from a random direction with a random route |
| `A` | Toggle automatic demo traffic |
| `P` | Pause / resume |
| `Esc` | Quit |

Each key press spawns at most one car. Holding a key does not repeat, and a car
is only created when the required safe gap is available at the spawn point.

## Route colours

| Colour | Route |
| --- | --- |
| Blue | Straight through |
| Yellow | Left turn |
| Purple | Right turn |

The same legend is shown in the side panel.

## How it works

### Roads and routes

The map is 900 × 900 units with the junction centred at `(450, 450)`. Each
direction has one incoming lane and one outgoing lane, separated by a dashed
centre line. A route is an immutable path made of straight segments and
circular arcs:

* **Straight** — a straight line through the junction.
* **Right turn** — a 90° arc with radius `roadHalf - laneOffset = 30`.
* **Left turn** — a 90° arc with radius `roadHalf + laneOffset = 90`.

Vehicles are parametrised by distance along their path, so their position and
heading are always exact. Their route never changes.

### Safe following distance

Cars in the same lane are kept in order by their distance from the spawn point.
For every car the simulation computes the maximum distance it may advance:

```
max = min(
    current + speed * dt,
    leader.rear - safetyGap - vehicle.length/2,
    stopLine                   // only while the light is red
)
```

The result is clamped so a car never reverses. The same rule is applied when a
car is spawned: a new car is rejected unless the rearmost car in that lane has
already moved far enough away and the lane is below capacity. This makes
keyboard spamming impossible.

### Dynamic lane capacity

```
capacity = floor(lane_length / (vehicle_length + safety_gap))
         = floor(390 / (34 + 18))
         = 7
```

The HUD shows the live queue for each approach against this capacity. When a
green lane reaches capacity, its green time is extended up to 12 seconds. When
the controller selects the next lane, a full lane receives a large priority
bonus, and waiting time is added as an anti-starvation term.

### Traffic lights and collision avoidance

Each incoming lane has a two-colour light (red or green). The controller uses
one green approach at a time:

1. A green phase lasts between 4 and 12 seconds, depending on the queue.
2. The phase ends early when the lane is empty and the minimum green elapsed.
3. Every phase change is followed by a 2-second all-red clearance interval.
4. The all-red interval is extended while **any** vehicle still overlaps the
   junction.
5. The next green approach is chosen by queue pressure plus waiting time.

Because only one approach is green and the junction is empty before the next
green starts, left turns can never meet oncoming traffic. Cars that have already
crossed the stop line are committed and always clear the junction.

### Extra features

* Smooth frame-based animation at 60 fps.
* Rounded car bodies with windows, headlights, tail lights, wheels and shadows.
* Glowing traffic-light lamps.
* Live HUD with phase timer, per-lane queues, capacity, route legend and
  spawn feedback.
* Automatic demo traffic (`A`) for observing congestion without pressing keys.
* Headless model tests for path geometry, spawn safety, car following and the
  light controller.

## Project layout

```
src/main/java/jraffic/
├── App.java                     JavaFX entry point and keyboard input
├── model/                       Geometry, vehicles, lanes, traffic lights
│   ├── Approach.java
│   ├── Direction.java
│   ├── IntersectionGeometry.java
│   ├── Lane.java
│   ├── Route.java
│   ├── RoutePath.java
│   ├── TrafficLight.java
│   ├── Vec2.java
│   └── Vehicle.java
├── sim/
│   ├── Simulation.java          Headless update loop and spawning
│   └── TrafficLightController.java
└── ui/
    └── SimulationView.java      Canvas renderer and HUD

src/test/java/jraffic/           JUnit 5 model tests
```
