import json
from pathlib import Path
import tempfile
import unittest

from tools.render_timeline_frame import render_timeline_frame

class TimelineFrameRenderTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.scene = self.root / "scene.json"
        self.timeline = self.root / "timeline.json"
        self.output = self.root / "frame.svg"
        self.scene.write_text(json.dumps({"version": 1, "objects": [
            {"id": "box", "type": "rect", "x": 0, "y": 0,
             "width": 20, "height": 10, "fill": "#336699"}
        ]}), encoding="utf-8")
        self.timeline.write_text(json.dumps({"version": 1, "fps": 10, "duration": 2,
            "tracks": [{"object_id": "box", "property": "x",
                        "keys": [{"frame": 0, "value": 0}, {"frame": 20, "value": 100}]}]}),
            encoding="utf-8")

    def tearDown(self):
        self.temp.cleanup()

    def test_renders_sampled_frame(self):
        self.assertEqual(render_timeline_frame(self.scene, self.timeline, 10, self.output), 0)
        self.assertIn('x="50.0"', self.output.read_text(encoding="utf-8"))

    def test_rejects_invalid_timeline_without_output(self):
        self.timeline.write_text('{"version":1,"fps":0,"duration":2,"tracks":[]}', encoding="utf-8")
        self.assertEqual(render_timeline_frame(self.scene, self.timeline, 0, self.output), 2)
        self.assertFalse(self.output.exists())

    def test_refuses_overwrite_by_default(self):
        self.output.write_text("preserve", encoding="utf-8")
        self.assertEqual(render_timeline_frame(self.scene, self.timeline, 0, self.output), 2)
        self.assertEqual(self.output.read_text(encoding="utf-8"), "preserve")

    def test_rejects_output_symlink_even_with_overwrite(self):
        target = self.root / "preserved.txt"
        target.write_text("preserve", encoding="utf-8")
        try:
            self.output.symlink_to(target)
        except (OSError, NotImplementedError):
            self.skipTest("symlink creation is unavailable")
        self.assertEqual(render_timeline_frame(self.scene, self.timeline, 0, self.output, overwrite=True), 2)
        self.assertEqual(target.read_text(encoding="utf-8"), "preserve")

    def test_rejects_output_alias_to_input(self):
        alias = self.root / "scene-alias.json"
        try:
            alias.hardlink_to(self.scene)
        except (OSError, NotImplementedError):
            self.skipTest("hard links are unavailable")
        self.assertEqual(render_timeline_frame(self.scene, self.timeline, 0, alias, overwrite=True), 2)
        self.assertEqual(json.loads(self.scene.read_text(encoding="utf-8"))["objects"][0]["x"], 0)

if __name__ == "__main__":
    unittest.main()
