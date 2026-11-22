#!/usr/bin/env blender -b -P
"""
Blender script to create 3D model of the access control faceplate (baquela):
- Lock mechanism (cerrojo/servo)
- LED RGB indicator
- 4x4 Keypad
- UART connector
- MS1117 3.3V regulator module
- nRF24L01 transceiver
"""

import bpy
import math
from mathutils import Vector, Euler

# Clear scene
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete()

# Materials
def create_material(name, color, metallic=0.0, roughness=0.5, emission=None):
    mat = bpy.data.materials.new(name=name)
    mat.use_nodes = True
    nodes = mat.node_tree.nodes
    links = mat.node_tree.links
    # Clear default nodes
    for n in nodes:
        nodes.remove(n)
    # Create fresh principled BSDF
    bsdf = nodes.new(type='ShaderNodeBsdfPrincipled')
    bsdf.location = (0, 0)
    out = nodes.new(type='ShaderNodeOutputMaterial')
    out.location = (300, 0)
    links.new(bsdf.outputs["BSDF"], out.inputs["Surface"])
    bsdf.inputs["Base Color"].default_value = (*color, 1.0)
    bsdf.inputs["Metallic"].default_value = metallic
    bsdf.inputs["Roughness"].default_value = roughness
    if emission:
        bsdf.inputs["Emission Color"].default_value = (*emission, 1.0)
        bsdf.inputs["Emission Strength"].default_value = 5.0
    return mat

MAT_BLACK = create_material("Black Plastic", (0.05, 0.05, 0.05), roughness=0.3)
MAT_DARK_GRAY = create_material("Dark Gray", (0.2, 0.2, 0.2), roughness=0.4)
MAT_LIGHT_GRAY = create_material("Light Gray", (0.4, 0.4, 0.4), roughness=0.5)
MAT_WHITE = create_material("White", (0.9, 0.9, 0.9), roughness=0.6)
MAT_RED = create_material("Red", (0.8, 0.0, 0.0), roughness=0.3)
MAT_GREEN = create_material("Green", (0.0, 0.7, 0.0), roughness=0.3)
MAT_BLUE = create_material("Blue", (0.0, 0.0, 0.8), roughness=0.3)
MAT_RGB_OFF = create_material("RGB LED Off", (0.1, 0.1, 0.1), roughness=0.1)
MAT_RGB_ON = create_material("RGB LED On", (0.1, 0.1, 0.1), emission=(1.0, 0.3, 0.0), roughness=0.1)
MAT_GOLD = create_material("Gold Pins", (0.9, 0.75, 0.2), metallic=1.0, roughness=0.2)
MAT_SILVER = create_material("Silver", (0.75, 0.75, 0.8), metallic=0.8, roughness=0.3)
MAT_COPPER = create_material("Copper", (0.7, 0.4, 0.2), metallic=0.9, roughness=0.3)
MAT_GREEN_PCB = create_material("PCB Green", (0.0, 0.3, 0.05), roughness=0.4)
MAT_BLUE_PCB = create_material("PCB Blue", (0.05, 0.1, 0.3), roughness=0.4)

def add_cube(name, location, scale, rotation=(0,0,0), material=None):
    bpy.ops.mesh.primitive_cube_add(size=1, location=location, rotation=rotation)
    obj = bpy.context.active_object
    obj.name = name
    obj.scale = scale
    if material:
        obj.data.materials.append(material)
    return obj

def add_cylinder(name, location, radius, depth, rotation=(0,0,0), material=None, vertices=32):
    bpy.ops.mesh.primitive_cylinder_add(radius=radius, depth=depth, location=location, rotation=rotation, vertices=vertices)
    obj = bpy.context.active_object
    obj.name = name
    if material:
        obj.data.materials.append(material)
    return obj

def add_torus(name, location, major_radius, minor_radius, rotation=(0,0,0), material=None):
    bpy.ops.mesh.primitive_torus_add(major_radius=major_radius, minor_radius=minor_radius, location=location, rotation=rotation)
    obj = bpy.context.active_object
    obj.name = name
    if material:
        obj.data.materials.append(material)
    return obj

def apply_boolean(obj, target, operation='DIFFERENCE'):
    mod = obj.modifiers.new(name="Bool", type='BOOLEAN')
    mod.operation = operation
    mod.object = target
    bpy.context.view_layer.objects.active = obj
    bpy.ops.object.modifier_apply(modifier="Bool")
    bpy.data.objects.remove(target, do_unlink=True)

# ============================================================
# BASE PLATE (FACE PLATE)
# ============================================================
base = add_cube("Faceplate_Base", (0, 0, 2.5), (70, 50, 2.5), material=MAT_DARK_GRAY)

# Mounting holes (4 corners)
for x, y in [(-65, -45), (65, -45), (-65, 45), (65, 45)]:
    hole = add_cylinder(f"Mount_Hole_{x}_{y}", (x, y, 2.5), 3, 10, rotation=(math.pi/2, 0, 0))
    apply_boolean(base, hole)

# ============================================================
# 1. CERROJO / SERVO MG90S (Lock mechanism)
# ============================================================
# Servo body
servo_body = add_cube("Servo_Body", (-50, 0, 10), (12, 8, 10), material=MAT_BLACK)

# Servo mounting tabs
for y in [-10, 10]:
    tab = add_cube(f"Servo_Tab_{y}", (-50, y, 10), (3, 1.5, 8), material=MAT_BLACK)

# Output shaft
shaft = add_cylinder("Servo_Shaft", (-50, 0, 22), 3, 8, rotation=(math.pi/2, 0, 0), material=MAT_SILVER)

# Lock bolt (deadbolt)
bolt = add_cube("Lock_Bolt", (-65, 0, 22), (8, 4, 16), material=MAT_SILVER)
bolt.rotation_euler = (0, 0, 0)

# Strike plate on frame side
strike = add_cube("Strike_Plate", (-75, 0, 10), (2, 12, 8), material=MAT_SILVER)

# Servo horn on shaft
horn = add_cube("Servo_Horn", (-50, 0, 26), (10, 1.5, 2), material=MAT_BLACK)

# Servo wires
for i, color in [(0, MAT_RED), (1, MAT_BLACK), (2, MAT_BROWN if (MAT_BROWN := create_material("Brown", (0.4, 0.2, 0.05))) else MAT_DARK_GRAY)]:
    wire = add_cylinder(f"Servo_Wire_{i}", (-50, 8 + i*2, 10), 0.6, 30, rotation=(0, math.pi/2, 0), material=color)

# ============================================================
# 2. LED RGB (WS2812B / common anode 5mm)
# ============================================================
led_pos = (45, 35, 10)
# LED package
led_pkg = add_cylinder("LED_RGB_Package", led_pos, 2.5, 4, material=MAT_RGB_OFF)
# LED dome
led_dome = add_cylinder("LED_RGB_Dome", (led_pos[0], led_pos[1], led_pos[2] + 3), 2.5, 2, material=MAT_RGB_ON)
# LED pins (4 pins for RGB + common)
for i, angle in enumerate([0, 90, 180, 270]):
    rad = math.radians(angle)
    pin = add_cylinder(f"LED_Pin_{i}",
                       (led_pos[0] + 2.8*math.cos(rad), led_pos[1] + 2.8*math.sin(rad), led_pos[2] - 2),
                       0.3, 6, rotation=(math.pi/2, 0, 0), material=MAT_SILVER)

# ============================================================
# 3. KEYPAD 4x4 (16 keys)
# ============================================================
kp_origin = (-15, -30, 6)  # bottom-left of keypad
key_w, key_h, key_d = 8, 8, 3
gap = 1

for row in range(4):
    for col in range(4):
        x = kp_origin[0] + col * (key_w + gap)
        y = kp_origin[1] + row * (key_h + gap)
        z = kp_origin[2]

        # Key cap
        key = add_cube(f"Key_{row}_{col}", (x + key_w/2, y + key_h/2, z + key_d/2),
                       (key_w/2 - 0.5, key_h/2 - 0.5, key_d/2), material=MAT_LIGHT_GRAY)

        # Key legend (texture would be better, using small cube as placeholder)
        legend = add_cube(f"Key_Legend_{row}_{col}", (x + key_w/2, y + key_h/2, z + key_d + 0.2),
                          (2, 2, 0.2), material=MAT_BLACK)

# Keypad PCB
kp_pcb = add_cube("Keypad_PCB", (kp_origin[0] + 1.5*(key_w+gap), kp_origin[1] + 1.5*(key_h+gap), 2),
                  (2*(key_w+gap), 2*(key_h+gap), 1.5), material=MAT_GREEN_PCB)

# Keypad connector (flat flex)
ffc = add_cube("Keypad_FFC", (kp_origin[0] + 1.5*(key_w+gap), kp_origin[1] - 15, 3),
               (12, 8, 0.5), material=MAT_WHITE)

# ============================================================
# 4. UART CONNECTOR (4-pin JST / pin header)
# ============================================================
uart_pos = (45, -35, 8)
# Header shroud
shroud = add_cube("UART_Shroud", uart_pos, (6, 4, 6), material=MAT_BLACK)
# Pins
for i in range(4):
    pin = add_cylinder(f"UART_Pin_{i}", (uart_pos[0] - 4.5 + i*3, uart_pos[1], uart_pos[2] + 5),
                       0.5, 8, rotation=(math.pi/2, 0, 0), material=MAT_GOLD)
# Labels
labels = ["VCC", "TX", "RX", "GND"]
for i, label in enumerate(labels):
    txt = add_cube(f"UART_Label_{label}", (uart_pos[0] - 4.5 + i*3, uart_pos[1] - 8, uart_pos[2] + 2),
                   (2, 1, 0.3), material=MAT_WHITE)

# ============================================================
# 5. MS1117 3.3V REGULATOR MODULE (SOT-223 on small PCB)
# ============================================================
vreg_pos = (45, 0, 8)
# Module PCB
vreg_pcb = add_cube("VReg_PCB", vreg_pos, (12, 8, 1.6), material=MAT_GREEN_PCB)
# MS1117 package (SOT-223)
vreg_ic = add_cube("MS1117_IC", (vreg_pos[0], vreg_pos[1], vreg_pos[2] + 2.5), (6.5, 3.5, 1.8), material=MAT_BLACK)
# Tab (large thermal pad)
tab = add_cube("MS1117_Tab", (vreg_pos[0] + 5, vreg_pos[1], vreg_pos[2] + 2.5), (2, 3.5, 1.8), material=MAT_SILVER)
# Pins (4 visible)
for i in range(4):
    pin = add_cylinder(f"MS1117_Pin_{i}",
                       (vreg_pos[0] - 3.2 + i*2.1, vreg_pos[1] - 2.5, vreg_pos[2] + 1.5),
                       0.4, 3, rotation=(math.pi/2, 0, 0), material=MAT_SILVER)
# Input/Output capacitors
for i, (cap_x, label) in enumerate([(-5, "C_IN"), (5, "C_OUT")]):
    cap = add_cylinder(f"VReg_{label}", (vreg_pos[0] + cap_x, vreg_pos[1] + 5, vreg_pos[2] + 4),
                       1.5, 5, material=MAT_DARK_GRAY)
    # Cap markings
    mark = add_cube(f"VReg_{label}_Mark", (vreg_pos[0] + cap_x, vreg_pos[1] + 5, vreg_pos[2] + 6.5),
                    (1, 0.3, 0.3), material=MAT_WHITE)

# Pin header for module
for i in range(4):
    pin = add_cylinder(f"VReg_Header_{i}", (vreg_pos[0] - 4.5 + i*3, vreg_pos[1], vreg_pos[2] - 2),
                       0.5, 6, rotation=(math.pi/2, 0, 0), material=MAT_GOLD)

# ============================================================
# 6. nRF24L01+ MODULE (8-pin header + chip + antenna)
# ============================================================
nrf_pos = (-15, 35, 8)
# Module PCB (27mm x 13mm typical)
nrf_pcb = add_cube("NRF24_PCB", nrf_pos, (13.5, 6.5, 1.6), material=MAT_GREEN_PCB)
# nRF24L01+ chip (QFN 20, 4x4mm)
nrf_chip = add_cube("NRF24_Chip", (nrf_pos[0], nrf_pos[1] - 2, nrf_pos[2] + 2), (4, 4, 1), material=MAT_BLACK)
# Chip marking
mark = add_cube("NRF24_Mark", (nrf_pos[0], nrf_pos[1] - 2, nrf_pos[2] + 3), (3, 0.5, 0.3), material=MAT_WHITE)

# Crystal oscillator
xtal = add_cylinder("NRF24_Xtal", (nrf_pos[0] + 5, nrf_pos[1] - 2, nrf_pos[2] + 3), 1, 3, material=MAT_SILVER)

# 8-pin header (2x4)
for row in range(2):
    for col in range(4):
        pin = add_cylinder(f"NRF24_Pin_{row}_{col}",
                          (nrf_pos[0] - 4.5 + col*3, nrf_pos[1] + 4 - row*5, nrf_pos[2] - 2),
                          0.5, 6, rotation=(math.pi/2, 0, 0), material=MAT_GOLD)

# Onboard PCB antenna (meander trace)
ant_path = [
    (nrf_pos[0] + 6, nrf_pos[1] + 5, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] + 5, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] + 3, nrf_pos[2] + 1),
    (nrf_pos[0] + 6, nrf_pos[1] + 3, nrf_pos[2] + 1),
    (nrf_pos[0] + 6, nrf_pos[1] + 1, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] + 1, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] - 1, nrf_pos[2] + 1),
    (nrf_pos[0] + 6, nrf_pos[1] - 1, nrf_pos[2] + 1),
    (nrf_pos[0] + 6, nrf_pos[1] - 3, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] - 3, nrf_pos[2] + 1),
    (nrf_pos[0] + 12, nrf_pos[1] - 5, nrf_pos[2] + 1),
]

# Create antenna as thin copper traces
for i in range(len(ant_path) - 1):
    p1, p2 = Vector(ant_path[i]), Vector(ant_path[i+1])
    mid = (p1 + p2) / 2
    length = (p2 - p1).length
    angle = math.atan2(p2.y - p1.y, p2.x - p1.x)
    trace = add_cube(f"NRF24_Ant_{i}", mid, (length/2 + 0.1, 0.3, 0.2), rotation=(0, 0, angle), material=MAT_COPPER)

# ============================================================
# WIRING HARNESS (representative)
# ============================================================
wire_paths = [
    # Servo to VReg
    [(-50, 0, 10), (-30, 5, 10), (45, 0, 8)],
    # LED to VReg
    [(45, 35, 10), (45, 15, 10), (45, 0, 8)],
    # Keypad to UART area
    [(-15, -30, 6), (-5, -30, 6), (45, -35, 8)],
    # nRF to VReg
    [(-15, 35, 8), (-5, 35, 8), (45, 0, 8)],
]

for i, path in enumerate(wire_paths):
    for j in range(len(path) - 1):
        p1, p2 = Vector(path[j]), Vector(path[j+1])
        mid = (p1 + p2) / 2
        length = (p2 - p1).length
        if length < 0.1:
            continue
        angle_z = math.atan2(p2.y - p1.y, p2.x - p1.x)
        angle_y = math.atan2(p2.z - p1.z, math.sqrt((p2.x - p1.x)**2 + (p2.y - p1.y)**2))
        wire = add_cylinder(f"Wire_{i}_{j}", mid, 0.6, length,
                           rotation=(angle_y, 0, angle_z), material=MAT_BLACK)

# ============================================================
# LABELS / ANNOTATIONS
# ============================================================
annotations = [
    ("Cerrojo/Servo MG90S", (-50, 0, 35)),
    ("LED RGB WS2812B", (45, 35, 20)),
    ("Keypad 4x4", (-15, -30, 20)),
    ("UART (VCC/TX/RX/GND)", (45, -35, 20)),
    ("MS1117 3.3V Reg", (45, 0, 20)),
    ("nRF24L01+", (-15, 35, 20)),
]

for text, pos in annotations:
    # Use empty with custom property for label
    empty = bpy.data.objects.new(text, None)
    empty.empty_display_type = 'PLAIN_AXES'
    empty.empty_display_size = 5
    empty.location = pos
    bpy.context.collection.objects.link(empty)

# ============================================================
# CAMERA & LIGHTING
# ============================================================
# Camera
bpy.ops.object.camera_add(location=(0, -150, 80), rotation=(math.radians(60), 0, 0))
cam = bpy.context.active_object
cam.name = "Camera_Main"
bpy.context.scene.camera = cam
cam.data.lens = 35

# Lights
for i, (loc, energy) in enumerate([
    ((50, -50, 100), 1000),
    ((-50, -50, 100), 500),
    ((0, 50, 100), 300),
]):
    bpy.ops.object.light_add(type='AREA', location=loc, rotation=(math.radians(-60), 0, 0))
    light = bpy.context.active_object
    light.name = f"Area_Light_{i}"
    light.data.energy = energy
    light.data.size = 30

# ============================================================
# RENDER SETTINGS
# ============================================================
bpy.context.scene.render.engine = 'CYCLES'
bpy.context.scene.cycles.samples = 128
bpy.context.scene.render.resolution_x = 1920
bpy.context.scene.render.resolution_y = 1080
bpy.context.scene.render.film_transparent = True
bpy.context.scene.view_settings.look = 'AgX - Medium High Contrast'

# ============================================================
# EXPORT / SAVE
# ============================================================
output_path = "/home/craos6518/Documentos/AetherNet-IoT-Autonomous-Rover/baquela_hardware.blend"
bpy.ops.wm.save_as_mainfile(filepath=output_path)
print(f"Saved to {output_path}")

# Also export GLTF for web viewing
gltf_path = "/home/craos6518/Documentos/AetherNet-IoT-Autonomous-Rover/baquela_hardware.gltf"
bpy.ops.export_scene.gltf(filepath=gltf_path, export_format='GLTF_SEPARATE')
print(f"Exported GLTF to {gltf_path}")

print("Baquela hardware model created successfully!")