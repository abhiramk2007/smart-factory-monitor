import ezdxf

# Create new DXF
doc = ezdxf.new("R2010")
msp = doc.modelspace()

# Set dimension text height to stay inside 2.5–3.5 mm (validator rule).
doc.dimstyles.get("Standard").dxf.dimtxt = 2.5

# Create layers (use built-in linetypes)
doc.layers.new(
    name="OBJECT",
    dxfattribs={"linetype": "CONTINUOUS", "lineweight": 35}
)

doc.layers.new(
    name="DIMENSION",
    dxfattribs={"linetype": "CONTINUOUS", "lineweight": 25}
)

doc.layers.new(
    name="CENTER",
    dxfattribs={"linetype": "CENTER", "lineweight": 25}
)

# Visible outline (rectangle)
msp.add_lwpolyline(
    [(0, 0), (100, 0), (100, 50), (0, 50), (0, 0)],
    dxfattribs={"layer": "OBJECT"}
)

# Center line
msp.add_line(
    (0, 25), (100, 25),
    dxfattribs={"layer": "CENTER"}
)

# Dimension
dim = msp.add_linear_dim(
    base=(0, -10),
    p1=(0, 0),
    p2=(100, 0),
    dxfattribs={"layer": "DIMENSION"}
)
dim.render()

doc.saveas("test.dxf")
print("test.dxf created successfully")

