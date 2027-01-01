"""Tests for the safe scene-to-SVG file bridge."""
import json
from pathlib import Path
import tempfile
import unittest

from tools.render_scene_file import render_file


class RenderSceneFileTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.source = self.root / "scene.json"
        self.output = self.root / "preview.svg"
        self.scene = {"version": 1, "objects": [
            {"id": "box", "type": "rect", "x": 10, "y": 20,
             "width": 80, "height": 40, "fill": "#336699",
             "rotation": 0, "opacity": 1}
        ]}
        self.source.write_text(json.dumps(self.scene), encoding="utf-8")

    def tearDown(self):
        self.temp.cleanup()

    def test_renders_valid_scene(self):
        self.assertEqual(render_file(self.source, self.output), 0)
        result = self.output.read_text(encoding="utf-8")
        self.assertIn("<svg", result)
        self.assertIn('<rect x="10.0"', result)

    def test_refuses_to_overwrite_without_explicit_flag(self):
        self.output.write_text("keep", encoding="utf-8")
        self.assertEqual(render_file(self.source, self.output), 2)
        self.assertEqual(self.output.read_text(encoding="utf-8"), "keep")

    def test_explicit_overwrite_is_supported(self):
        self.output.write_text("old", encoding="utf-8")
        self.assertEqual(render_file(self.source, self.output, overwrite=True), 0)
        self.assertIn("<svg", self.output.read_text(encoding="utf-8"))

    def test_rejects_invalid_scene_without_creating_output(self):
        self.source.write_text('{"version":1,"objects":[{"id":"x","type":"script"}]}',
                               encoding="utf-8")
        self.assertEqual(render_file(self.source, self.output), 2)
        self.assertFalse(self.output.exists())

    def test_rejects_input_output_alias(self):
        self.assertEqual(render_file(self.source, self.source), 2)
        self.assertIn('"objects"', self.source.read_text(encoding="utf-8"))


if __name__ == "__main__":
    unittest.main()
