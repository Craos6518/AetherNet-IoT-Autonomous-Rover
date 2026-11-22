#!/usr/bin/env blender -b -P
"""
Blender inspection script for static CAD model (Baquela hardware assembly).
Checks component placement, bounding boxes, naming, and structure.
"""

import bpy
import math
from mathutils import Vector

# Load the blend file
blend_path = "/home/craos6518/Documentos/AetherNet-IoT-Autonomous-Rover/baquela_hardware.blend"
bpy.ops.wm.open_mainfile(filepath=blend_path)

print("=" * 60)
print("BAQUELA HARDWARE ASSEMBLY - STATIC MODEL INSPECTION")
print("=" * 60)

# 1. SCENE INVENTORY
print("\n### SCENE INVENTORY")
print("-" * 40)

meshes = [obj for obj in bpy.data.objects if obj.type == 'MESH']
cameras = [obj for obj in bpy.data.objects if obj.type == 'CAMERA']
lights = [obj for obj in bpy.data.objects if obj.type == 'LIGHT']
empties = [obj for obj in bpy.data.objects if obj.type == 'EMPTY']

print(f"Mesh objects: {len(meshes)}")
print(f"Cameras: {len(cameras)}")
print(f"Lights: {len(lights)}")
print(f"Empties/Annotations: {len(empties)}")

# Group by component prefix
component_groups = {}
for obj in meshes:
    # Extract component name (first part before _)
    parts = obj.name.split('_')
    prefix = parts[0] if parts else 'Unknown'
    if prefix not in component_groups:
        component_groups[prefix] = []
    component_groups[prefix].append(obj.name)

print("\nComponent groups:")
for prefix, objs in sorted(component_groups.items()):
    print(f"  {prefix}: {len(objs)} objects")

# 2. COMPONENT BOUNDING BOXES & WORLD POSITIONS
print("\n### COMPONENT BOUNDS & POSITIONS")
print("-" * 40)

for obj in meshes:
    # World bounding box corners
    bbox_corners = [obj.matrix_world @ Vector(corner) for corner in obj.bound_box]

    min_corner = Vector((
        min(c.x for c in bbox_corners),
        min(c.y for c in bbox_corners),
        min(c.z for c in bbox_corners)
    ))
    max_corner = Vector((
        max(c.x for c in bbox_corners),
        max(c.y for c in bbox_corners),
        max(c.z for c in bbox_corners)
    ))

    center = (min_corner + max_corner) / 2
    size = max_corner - min_corner

    print(f"\n{obj.name}:")
    print(f"  Center: ({center.x:.1f}, {center.y:.1f}, {center.z:.1f}) mm")
    print(f"  Size:   ({size.x:.1f} × {size.y:.1f} × {size.z:.1f}) mm")
    print(f"  Min:    ({min_corner.x:.1f}, {min_corner.y:.1f}, {min_corner.z:.1f})")
    print(f"  Max:    ({max_corner.x:.1f}, {max_corner.y:.1f}, {max_corner.z:.1f})")

    # Materials
    mats = [slot.material.name for slot in obj.material_slots if slot.material]
    if mats:
        print(f"  Materials: {', '.join(set(mats))}")

# 3. EXPECTED COMPONENT CHECKLIST
print("\n### EXPECTED COMPONENTS CHECKLIST")
print("-" * 40)

expected = {
    "Faceplate_Base": "Base plate 140×100×5mm with 4 mounting holes",
    "Servo_Body": "MG90S servo body at (-50, 0, 10)",
    "Servo_Shaft": "Output shaft at (-50, 0, 22)",
    "Lock_Bolt": "Deadbolt at (-65, 0, 22)",
    "Strike_Plate": "Strike plate at (-75, 0, 10)",
    "Servo_Horn": "Servo horn on shaft",
    "LED_RGB_Package": "WS2812B package at (45, 35, 10)",
    "LED_RGB_Dome": "LED dome lens",
    "Key_0_0": "Keypad 4×4 keys (16 total)",
    "Keypad_PCB": "Keypad PCB",
    "Keypad_FFC": "Flat-flex connector",
    "UART_Shroud": "4-pin UART header at (45, -35, 8)",
    "VReg_PCB": "MS1117 module PCB at (45, 0, 8)",
    "MS1117_IC": "SOT-223 regulator",
    "NRF24_PCB": "nRF24L01+ module PCB at (-15, 35, 8)",
    "NRF24_Chip": "QFN chip",
    "NRF24_Xtal": "Crystal oscillator",
}

found_count = 0
for expected_name, description in expected.items():
    matches = [obj for obj in meshes if expected_name in obj.name]
    if matches:
        print(f"  ✓ {expected_name} — {description}")
        found_count += 1
    else:
        print(f"  ✗ MISSING: {expected_name} — {description}")

print(f"\nFound: {found_count}/{len(expected)} expected components")

# 4. OVERALL ASSEMBLY BOUNDS
print("\n### OVERALL ASSEMBLY BOUNDS")
print("-" * 40)

all_corners = []
for obj in meshes:
    all_corners.extend([obj.matrix_world @ Vector(c) for c in obj.bound_box])

if all_corners:
    min_all = Vector((min(c.x for c in all_corners), min(c.y for c in all_corners), min(c.z for c in all_corners)))
    max_all = Vector((max(c.x for c in all_corners), max(c.y for c in all_corners), max(c.z for c in all_corners)))
    center_all = (min_all + max_all) / 2
    size_all = max_all - min_all

    print(f"Assembly center: ({center_all.x:.1f}, {center_all.y:.1f}, {center_all.z:.1f}) mm")
    print(f"Assembly size:   ({size_all.x:.1f} × {size_all.y:.1f} × {size_all.z:.1f}) mm")
    print(f"Faceplate footprint: {size_all.x:.0f} × {size_all.y:.0f} mm")

# 5. MATERIAL CHECK
print("\n### MATERIALS USED")
print("-" * 40)
all_mats = set()
for obj in meshes:
    for slot in obj.material_slots:
        if slot.material:
            all_mats.add(slot.material.name)
for mat in sorted(all_mats):
    print(f"  - {mat}")

# 6. VERTEX/TRIANGLE COUNT
print("\n### GEOMETRY STATISTICS")
print("-" * 40)
total_verts = 0
total_tris = 0
for obj in meshes:
    mesh = obj.data
    total_verts += len(mesh.vertices)
    # Approximate triangles (each poly with n verts = n-2 tris)
    for poly in mesh.polygons:
        total_tris += len(poly.vertices) - 2

print(f"Total vertices: {total_verts:,}")
print(f"Total triangles: {total_tris:,}")

# 7. CAMERA & RENDER SETTINGS
print("\n### CAMERA & RENDER")
print("-" * 40)
for cam in cameras:
    print(f"Camera: {cam.name}")
    print(f"  Location: ({cam.location.x:.1f}, {cam.location.y:.1f}, {cam.location.z:.1f})")
    print(f"  Rotation: ({math.degrees(cam.rotation_euler.x):.1f}°, {math.degrees(cam.rotation_euler.y):.1f}°, {math.degrees(cam.rotation_euler.z):.1f}°)")
    print(f"  Lens: {cam.data.lens}mm")

scene = bpy.context.scene
print(f"\nRender engine: {scene.render.engine}")
print(f"Resolution: {scene.render.resolution_x} × {scene.render.resolution_y}")
print(f"Samples: {scene.cycles.samples if hasattr(scene.cycles, 'samples') else 'N/A'}")

print("\n" + "=" * 60)
print("INSPECTION COMPLETE")
print("=" * 60)