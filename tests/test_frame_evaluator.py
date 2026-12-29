import unittest

from tools.frame_evaluator import evaluate_frame


class FrameEvaluatorTests(unittest.TestCase):
    def setUp(self):
        self.scene = {"version": 1, "objects": [
            {"id": "box", "type": "rect", "x": 0, "y": 4, "width": 10, "height": 8}
        ]}
        self.timeline = {"version": 1, "fps": 10, "duration": 2, "tracks": [
            {"object_id": "box", "property": "x", "keys": [
                {"frame": 0, "value": 0}, {"frame": 20, "value": 100}]},
            {"object_id": "box", "property": "opacity", "keys": [
                {"frame": 0, "value": 1}, {"frame": 20, "value": 0}]}
        ]}

    def test_applies_multiple_tracks(self):
        result = evaluate_frame(self.scene, self.timeline, 10)
        self.assertEqual(result["objects"][0]["x"], 50)
        self.assertEqual(result["objects"][0]["opacity"], 0.5)

    def test_does_not_mutate_source_scene(self):
        evaluate_frame(self.scene, self.timeline, 10)
        self.assertEqual(self.scene["objects"][0]["x"], 0)

    def test_clamps_before_and_after_timeline(self):
        self.assertEqual(evaluate_frame(self.scene, self.timeline, -5)["objects"][0]["x"], 0)
        self.assertEqual(evaluate_frame(self.scene, self.timeline, 99)["objects"][0]["x"], 100)

    def test_rejects_unknown_target(self):
        self.timeline["tracks"][0]["object_id"] = "missing"
        with self.assertRaises(ValueError):
            evaluate_frame(self.scene, self.timeline, 1)

    def test_rejects_non_finite_frame(self):
        with self.assertRaises(ValueError):
            evaluate_frame(self.scene, self.timeline, float("nan"))


if __name__ == "__main__":
    unittest.main()
