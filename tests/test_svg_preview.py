import unittest
from tools.svg_preview import render_svg


class SvgPreviewTests(unittest.TestCase):
    def test_renders_supported_primitives(self):
        scene = {"version": 1, "objects": [
            {"id": "r", "type": "rect", "width": 20, "height": 10, "fill": "#fff"},
            {"id": "c", "type": "circle", "radius": 5},
            {"id": "l", "type": "line", "width": 8, "height": 9},
            {"id": "t", "type": "text", "text": "<safe>"}
        ]}
        svg = render_svg(scene, 320, 200)
        self.assertIn("<rect", svg)
        self.assertIn("<circle", svg)
        self.assertIn("<line", svg)
        self.assertIn("&lt;safe&gt;", svg)

    def test_rejects_invalid_viewport(self):
        with self.assertRaises(ValueError):
            render_svg({"version": 1, "objects": []}, 0, 100)

    def test_rejects_unknown_scene_operation(self):
        with self.assertRaises(ValueError):
            render_svg({"version": 1, "objects": [{"id": "x", "type": "script"}]})

    def test_does_not_emit_script_markup_from_text(self):
        svg = render_svg({"version": 1, "objects": [
            {"id": "t", "type": "text", "text": "<script>alert(1)</script>"}
        ]})
        self.assertNotIn("<script>", svg)
        self.assertIn("&lt;script&gt;", svg)

    def test_rejects_external_paint_references(self):
        scene = {"version": 1, "objects": [
            {"id": "r", "type": "rect", "width": 2, "height": 2,
             "fill": "url(https://example.invalid/payload.svg#paint)"}
        ]}
        with self.assertRaises(ValueError):
            render_svg(scene)

    def test_accepts_safe_named_and_hex_colors(self):
        scene = {"version": 1, "objects": [
            {"id": "a", "type": "rect", "width": 2, "height": 2, "fill": "orange"},
            {"id": "b", "type": "circle", "radius": 1, "stroke": "#abc8"}
        ]}
        svg = render_svg(scene)
        self.assertIn('fill="orange"', svg)
        self.assertIn('stroke="#abc8"', svg)


if __name__ == "__main__":
    unittest.main()
