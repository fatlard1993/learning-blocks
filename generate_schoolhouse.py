#!/usr/bin/env python3
"""Generate the village schoolhouse templates, one per village biome.

Village Builder builds these when learning-blocks is installed beside it: a
one-room school of the village's own wood, rows of seats facing a green board,
bookshelves in the back corners, and on the teacher's lectern the class
register. Clicking the register asks whether to go to the classroom, the same
way in as /learn and the action menu (see Schoolhouse.java). The lectern is
also a librarian's job site, so the village gets a teacher.

The register is a book and quill marked with custom data, so a lectern somebody
builds by hand never becomes a way into the classroom.

Format, writer and grid follow village-mail's generate_structures.py (palette
entries {id, properties}, air written into every position above the ground row
so the building carves out what it lands in). Output is byte-for-byte
deterministic: the gzip header carries no mtime and no file name, and blocks are
written in sorted order. Run from the repo root:

    python3 generate_schoolhouse.py

Layout, shared by every biome (box 11 x 10 x 9):

    x: 0 . 1 2 3 4 5 6 7 8 9 . 10     walls x=1 and x=9, room x=2..8
    z: 0 apron, 1 front wall (door at x=5), 2..6 room, 7 back wall, 8 eave

    z=2,3  seats (stairs) either side of the aisle, a desk in front of each
    z=5    the lectern with the class register, facing the room
    z=7    the board, set into the back wall
"""

import gzip, io, os, struct

OUT_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)),
	'src/main/resources/data/learning-blocks-justfatlard/structure')

# The DataVersion of the target game's own village templates, whose palette
# entries are {id, properties}: this writes the format the game itself writes.
DATA_VERSION = 5136

# What Schoolhouse.java looks for on a lectern's book: keep the two in step.
REGISTER_KEY = 'learning-blocks-justfatlard'
REGISTER_VALUE = 'class_register'


# -- NBT writer -----------------------------------------------------------

class NBTWriter:
	def __init__(self):
		self.buf = io.BytesIO()

	def write_byte(self, v):  self.buf.write(struct.pack('b', v))
	def write_int(self, v):   self.buf.write(struct.pack('>i', v))

	def write_string(self, s):
		encoded = s.encode('utf-8')
		self.buf.write(struct.pack('>H', len(encoded)))
		self.buf.write(encoded)

	def write_named_tag(self, tag_type, name, value):
		self.write_byte(tag_type)
		self.write_string(name)
		self._write_payload(tag_type, value)

	def _write_payload(self, tag_type, value):
		if tag_type == 1:   self.write_byte(value)
		elif tag_type == 3: self.write_int(value)
		elif tag_type == 8: self.write_string(value)
		elif tag_type == 9:
			list_type, items = value
			self.write_byte(list_type)
			self.write_int(len(items))
			for item in items:
				self._write_payload(list_type, item)
		elif tag_type == 10:
			for child in value:
				self.write_named_tag(*child)
			self.write_byte(0)
		else:
			raise ValueError('unsupported tag type %d' % tag_type)


def write_structure(path, size, palette, blocks):
	root = [
		(3, 'DataVersion', DATA_VERSION),
		(9, 'size', (3, list(size))),
		(9, 'palette', (10, palette)),
		(9, 'blocks', (10, blocks)),
		(9, 'entities', (10, [])),
	]
	w = NBTWriter()
	w.write_named_tag(10, '', root)
	os.makedirs(os.path.dirname(path), exist_ok=True)
	with open(path, 'wb') as fh:
		with gzip.GzipFile(filename='', mode='wb', fileobj=fh, mtime=0) as gz:
			gz.write(w.buf.getvalue())


class Builder:
	"""A fixed box of blocks; a later put() at a position replaces an earlier one."""

	def __init__(self, size):
		self.size = size
		self.palette = []
		self.palette_idx = {}
		self.grid = {}

	def _state(self, name, props):
		key = (name, tuple(sorted((props or {}).items())))
		if key not in self.palette_idx:
			children = [(8, 'id', name)]
			if props:
				children.append((10, 'properties', [(8, k, str(v)) for k, v in sorted(props.items())]))
			self.palette_idx[key] = len(self.palette)
			self.palette.append(children)
		return self.palette_idx[key]

	def put(self, x, y, z, name, props=None, nbt=None):
		sx, sy, sz = self.size
		if not (0 <= x < sx and 0 <= y < sy and 0 <= z < sz):
			raise ValueError('%s at (%d,%d,%d) is outside the box' % (name, x, y, z))
		self.grid[(x, y, z)] = (name, props, nbt)

	def fill(self, x1, y1, z1, x2, y2, z2, name, props=None):
		for x in range(x1, x2 + 1):
			for y in range(y1, y2 + 1):
				for z in range(z1, z2 + 1):
					self.put(x, y, z, name, props)

	def counts(self):
		out = {}
		for name, _, _ in self.grid.values():
			if name != 'minecraft:air':
				out[name] = out.get(name, 0) + 1
		return out

	def save(self, path):
		sx, sy, sz = self.size
		# Air above the ground row, so the building clears whatever it lands in;
		# the ground row itself is left alone where nothing was put.
		for x in range(sx):
			for y in range(1, sy):
				for z in range(sz):
					self.grid.setdefault((x, y, z), ('minecraft:air', None, None))
		blocks = []
		for (x, y, z), (name, props, nbt) in sorted(self.grid.items()):
			children = [(9, 'pos', (3, [x, y, z])), (3, 'state', self._state(name, props))]
			if nbt:
				children.append((10, 'nbt', nbt))
			blocks.append(children)
		write_structure(path, self.size, self.palette, blocks)


# -- Per-biome materials -------------------------------------------------
# The same choices village-mail's post offices and poopsmith's latrines make,
# measured from each biome's vanilla houses: snowy and savanna villages have no
# cobblestone, desert ones no wood in their walls and flat roofs.

BIOMES = {
	'plains': dict(base='minecraft:cobblestone', floor='minecraft:oak_planks',
		wall='minecraft:oak_planks', post='minecraft:oak_log', stairs='minecraft:oak_stairs',
		slab='minecraft:oak_slab', door='minecraft:oak_door', seat='minecraft:oak_stairs',
		desk='minecraft:spruce_slab', window=True, roof='gable'),
	'taiga': dict(base='minecraft:cobblestone', floor='minecraft:spruce_planks',
		wall='minecraft:spruce_planks', post='minecraft:spruce_log', stairs='minecraft:spruce_stairs',
		slab='minecraft:spruce_slab', door='minecraft:spruce_door', seat='minecraft:spruce_stairs',
		desk='minecraft:birch_slab', window=True, roof='gable'),
	'snowy': dict(base='minecraft:spruce_planks', floor='minecraft:spruce_planks',
		wall='minecraft:spruce_planks', post='minecraft:stripped_spruce_log', stairs='minecraft:spruce_stairs',
		slab='minecraft:spruce_slab', door='minecraft:spruce_door', seat='minecraft:spruce_stairs',
		desk='minecraft:birch_slab', window=True, roof='gable'),
	'savanna': dict(base='minecraft:terracotta', floor='minecraft:acacia_planks',
		wall='minecraft:acacia_planks', post='minecraft:acacia_log', stairs='minecraft:acacia_stairs',
		slab='minecraft:acacia_slab', door='minecraft:acacia_door', seat='minecraft:acacia_stairs',
		desk='minecraft:oak_slab', window=True, roof='gable'),
	'desert': dict(base='minecraft:sandstone', floor='minecraft:smooth_sandstone',
		wall='minecraft:sandstone', post='minecraft:cut_sandstone', stairs='minecraft:sandstone_stairs',
		slab='minecraft:sandstone_slab', door='minecraft:jungle_door', seat='minecraft:jungle_stairs',
		desk='minecraft:jungle_slab', window=False, roof='flat'),
}

W, H, D = 11, 10, 9
WX0, WX1, WZ0, WZ1 = 1, 9, 1, 7
RX0, RX1, RZ0, RZ1 = 2, 8, 2, 6
DOOR_X = 5
RIDGE_Z = 4
LECTERN = (5, 1, 5)


def stair(facing, half='bottom'):
	return {'facing': facing, 'half': half, 'shape': 'straight', 'waterlogged': 'false'}


def axis_of(name):
	return name.endswith('_log') or name.endswith('_stem')


def pane(axis):
	props = {'east': 'false', 'west': 'false', 'north': 'false', 'south': 'false', 'waterlogged': 'false'}
	if axis == 'ew':
		props.update(east='true', west='true')
	else:
		props.update(north='true', south='true')
	return props


def build(biome, m):
	b = Builder((W, H, D))

	# y=0: foundation under the walls, a plank floor inside, a step to the door.
	for x in range(WX0, WX1 + 1):
		for z in range(WZ0, WZ1 + 1):
			inside = RX0 <= x <= RX1 and RZ0 <= z <= RZ1
			b.put(x, 0, z, m['floor'] if inside else m['base'])
	b.put(DOOR_X, 0, 0, m['stairs'], stair('south'))

	# y=1..3: walls, posts, the door, windows down both sides.
	for y in range(1, 4):
		for x in range(WX0, WX1 + 1):
			for z in range(WZ0, WZ1 + 1):
				if x in (WX0, WX1) or z in (WZ0, WZ1):
					b.put(x, y, z, m['base'] if y == 1 else m['wall'])
	for x in (WX0, WX1):
		for z in (WZ0, WZ1):
			b.fill(x, 1, z, x, 3, z, m['post'], {'axis': 'y'} if axis_of(m['post']) else None)
	door = {'half': 'lower', 'hinge': 'left', 'open': 'false', 'powered': 'false', 'facing': 'south'}
	b.put(DOOR_X, 1, WZ0, m['door'], door)
	b.put(DOOR_X, 2, WZ0, m['door'], dict(door, half='upper'))
	windows = [(DOOR_X - 2, WZ0, 'ew'), (DOOR_X + 2, WZ0, 'ew')]
	windows += [(x, z, 'ns') for x in (WX0, WX1) for z in (3, 5)]
	for x, z, axis in windows:
		if m['window']:
			b.put(x, 2, z, 'minecraft:glass_pane', pane(axis))
		else:
			b.put(x, 2, z, 'minecraft:air')

	# The board, set into the back wall, framed by it.
	b.fill(3, 2, WZ1, 7, 3, WZ1, 'minecraft:green_terracotta')

	# Seats facing the board, a desk in front of each, an aisle up the middle.
	for x in (2, 3, 7, 8):
		b.put(x, 1, 2, m['seat'], stair('north'))
		b.put(x, 1, 3, m['desk'], {'type': 'top', 'waterlogged': 'false'})

	# Bookshelves in the back corners, the lectern before the board facing the room.
	for x in (RX0, RX1):
		b.fill(x, 1, RZ1, x, 2, RZ1, 'minecraft:bookshelf')
	b.put(*LECTERN, 'minecraft:lectern', {'facing': 'north', 'has_book': 'true', 'powered': 'false'}, [
		(8, 'id', 'minecraft:lectern'),
		(10, 'Book', [
			(8, 'id', 'minecraft:writable_book'),
			(3, 'count', 1),
			(10, 'components', [
				(10, 'minecraft:custom_data', [(8, REGISTER_KEY, REGISTER_VALUE)]),
				(8, 'minecraft:custom_name', 'Class Register'),
			]),
		]),
		(3, 'Page', 0),
	])

	if m['roof'] == 'gable':
		gable_roof(b, m)
	else:
		flat_roof(b, m)

	b.save(os.path.join(OUT_DIR, 'schoolhouse_%s.nbt' % biome))
	return b.counts()


def gable_roof(b, m):
	"""Ridge along x at z=4, one block of overhang all round, a tie beam with two lanterns."""
	for x in range(WX0, WX1 + 1):
		for z in (WZ0, WZ1):
			b.put(x, 4, z, m['post'], {'axis': 'x'})
	for z in range(WZ0, WZ1 + 1):
		for x in (WX0, WX1):
			b.put(x, 4, z, m['post'], {'axis': 'z'})
	for x in range(RX0, RX1 + 1):
		b.put(x, 4, RIDGE_Z, m['post'], {'axis': 'x'})
	for x in (3, 7):
		b.put(x, 3, RIDGE_Z, 'minecraft:lantern', {'hanging': 'true', 'waterlogged': 'false'})

	for step, z in enumerate(range(0, RIDGE_Z)):
		y = 4 + step
		front, back = z, D - 1 - z
		for x in range(W):
			b.put(x, y, front, m['stairs'], stair('south'))
			b.put(x, y, back, m['stairs'], stair('north'))
		if z > 0:
			for x in (0, W - 1):
				b.put(x, y - 1, front, m['stairs'], stair('north', 'top'))
				b.put(x, y - 1, back, m['stairs'], stair('south', 'top'))
	for x in range(W):
		b.put(x, 4 + RIDGE_Z - 1, RIDGE_Z, m['wall'])
		b.put(x, 4 + RIDGE_Z, RIDGE_Z, m['slab'], {'type': 'bottom', 'waterlogged': 'false'})
	for x in (WX0, WX1):
		for z in range(RZ0, RZ1 + 1):
			b.put(x, 5, z, m['wall'])
		for z in range(RZ0 + 1, RZ1):
			b.put(x, 6, z, m['wall'])


def flat_roof(b, m):
	"""Desert: a solid deck and a parapet, as vanilla desert houses finish."""
	for x in range(WX0, WX1 + 1):
		for z in range(WZ0, WZ1 + 1):
			b.put(x, 4, z, m['wall'])
			if x in (WX0, WX1) or z in (WZ0, WZ1):
				b.put(x, 5, z, m['slab'], {'type': 'bottom', 'waterlogged': 'false'})
	for x in (3, 7):
		b.put(x, 3, RIDGE_Z, 'minecraft:lantern', {'hanging': 'true', 'waterlogged': 'false'})


if __name__ == '__main__':
	for biome, materials in BIOMES.items():
		counts = build(biome, materials)
		print('schoolhouse_%s: %s' % (biome, ', '.join(
			'%s %d' % (k.split(':')[1], v) for k, v in sorted(counts.items(), key=lambda kv: -kv[1]))))
