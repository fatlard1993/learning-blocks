"""Where a model sits in an inventory slot, so its icon can be centred and kept inside it.

A slot draws a model about the middle of its block, turned and scaled by its gui display. A
model that is not a block - a toy on the floor of its block, a plushie leaning to one side - is
drawn off centre, and one wider than a block runs out of the slot. This projects the model's
boxes the way the gui display turns them and gives the display that puts the middle of what is
drawn on the middle of the slot.
"""

import math

# Widest a model may be drawn, in slot pixels: a block at vanilla's gui display is 15.75 tall.
SLOT = 15.5


def _turn(point, axis, degrees):
    x, y, z = point
    a = math.radians(degrees)
    c, s = math.cos(a), math.sin(a)
    if axis == "x":
        return (x, y * c - z * s, y * s + z * c)
    if axis == "y":
        return (x * c + z * s, y, -x * s + z * c)
    return (x * c - y * s, x * s + y * c, z)


def _corners(elements):
    for element in elements:
        start, end = element["from"], element["to"]
        rotation = element.get("rotation")
        for x in (start[0], end[0]):
            for y in (start[1], end[1]):
                for z in (start[2], end[2]):
                    point = (x, y, z)
                    if rotation:
                        origin = rotation["origin"]
                        moved = _turn(tuple(p - o for p, o in zip(point, origin)),
                                      rotation["axis"], rotation["angle"])
                        point = tuple(p + o for p, o in zip(moved, origin))
                    yield point


def gui(elements, rotation, scale):
    """The gui display for these boxes: turned by `rotation`, at `scale` unless that runs out of
    the slot, and moved so what is drawn is centred."""
    xs, ys = [], []
    for point in _corners(elements):
        # About the block's middle, turned z, then y, then x, as a display's rotation is.
        point = tuple(p - 8 for p in point)
        point = _turn(point, "z", rotation[2])
        point = _turn(point, "y", rotation[1])
        point = _turn(point, "x", rotation[0])
        xs.append(point[0])
        ys.append(point[1])
    width, height = max(xs) - min(xs), max(ys) - min(ys)
    scale = min(scale, SLOT / max(width, height))
    middle_x, middle_y = (max(xs) + min(xs)) / 2, (max(ys) + min(ys)) / 2
    return {
        "rotation": list(rotation),
        "translation": [round(-middle_x * scale, 2), round(-middle_y * scale, 2), 0],
        "scale": [round(scale, 3)] * 3,
    }
