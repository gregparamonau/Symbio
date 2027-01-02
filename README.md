# Symbio

Symbio is a 2D pixel art game I've been working for a bit now about a robot in a sick person's body fighting illnesses. The main inspirations for this game are Hollow Knight, Celeste, and Jellycar, and other procedural things. My experience playing these games has heavily shaped what I see to be a good game, and I think shapes many decisions, notably some of the following:

- Player Movement is inspired by Celeste
- Combat is inspired by Hollow Knight / Silksong
- Enemies
- Graphics are inspired by Celeste & other pixel art games
- Physics System is inspired by Jellycar and some of my own ideas. This includes softbodies
- Level Editor was a necessary system for easy level design;

---

## Player Movement

Player Movement is finite-state-machine based, and has a `PlayerState` class composed of three methods:

- `enter()`, which specifies any setup before actually executing the state
- `update()`, executes the state, does necessary state functions
- `exit()`, cleanup after state

States include `Air`, `Dash`, `WallSlide`, `Ground` so far, but these might grow by 2-3 more when other abilities are added. For example, `Air` state is responsible for when the player is airborne. its `enter` function determines the appropriate amount of gravity and air friction to apply. `update()` applies gravity to change velocity, and handles state transitions. `exit()` is basically empty here, but could be useful for other states.

So far these abilities have been implemented:

- jump -> you can jump...
- wall jump / cling -> you can climb walls
- dash -> 6 directions, left and right an dthe diagonal variants

several more planned but shhh..

---

## Combat

Combat features a simple sword swing in 4 key directions, and deals damage. the down directions (and this is stolen from hollow knight) lets you hit enemies and stay airborne a bit longer. this also preserves momentum so it combos with movement. plans include you being able to slice softbodies into pieces (and enemies will eventually be softbodies), to pogo on softbodies, and other interactions between mechanics

![pogoing on a scuttler](symbio_pogo.png)

---

## Enemies

So far only one enemy, but I just made a general-purpose FSM system (which I'll probably end up using elsewhere), which I'm going to start using to create enemies. FSM has two components, states and transitions. states tell enemies how to move and behave, and transitions define how to transition between actions.

---

## Graphics

As of recently the rendering works through the GPU using LWJGL, GLFW (on Java), and OpenGL. A class called `GPU.java` handles everything related to GPU and boilerplate rendering. Every gameobject & `Animation` already had written rendering methods, I just had to change using Java Swing's `Graphics2D` with the methods I wrote in `GPU`. these include:

- `load_texture()`, this loads a texture into the GPU's texture buffers, and returns the texture id, that we hand to the object which owns the teture
- `draw_sprite()`, takes a sprite (texture id in opengl), and draws a quad using two triangles
- `draw_polygon()`, takes in sprite, and also triangulation data to render a polygon as a bunch of triangles
- `get_color_id()`, takes in a color, creates a texture of 1 pixel of that color, and returns `color_id`. used for filling quads and polygons a solid color by setting all uvs to whatever on this color id
- `bind_draw()`, takes the vertex data supplied by `draw_sprite()`, and `draw_polygon()` (which call this), and put it into a `FloatBuffer` and `IntBuffer`. 
- `submit()`, pops the newest draw call (coming from the two draw methods), and puts it into a `DrawCall` `ArrayList`, which is used for rendering. if two back-toback drawcalls share a texture they are merged.
- `render()`, loops through `DrawCall` array, takes appropriate vertices at appropriate indices from the Float and Int Buffers, sends ALL data to GPU in one go, and then gpu draws it to fbo, which gets scaled up to full screen (maintains pixel art). 

Then all previous `draw()` methods everywhere just call the appropriate GPU methods to submit it, and then they get drawn once per frame.

Other important things include procedural terrain sprite generation (which is necessary because of Beziers and Softbodies), the `Animation` class, but wtv.

![a room drawn by the GPU renderer](symbio_gpu.png)

---

## Physics and Softbodies

Physics handles collisions between entities and terrain, and also is heavily softbodies (because those are complicated to implement)

Rectangle, circle, and lines are buil-in methods that each class has. Bezier collisions use `Line` intersections, `Polygon` uses a special polygon collisoin method. There are also special corrective measures to make sure entities don't get trapped inside objects, called `displace()`, which pushes entities out of terrain / objects if they intersect.

Softbodies work with a node-spring system, where the spring deformation allows for the squishiness. Drag, shape-matching frames, and other methods are used to ensure stability and good collisions.

![softbody ball pit](symbio_softbodies.png)

---

## Level Editor

I made a leveleditor

![the level editor](symbio_editor.png)

---

## Future 

Plans to improve leveleditor for ease-of use / speed. implementing a graphics update for softbodies, environments, and player animations / interactions.
