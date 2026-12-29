import unittest

from tools.scene_model import SceneValidationError, validate_scene


class SceneModelTests(unittest.TestCase):
    def test_valid_scene_is_normalized_without_mutating_input(self):
        source = {"version": 1, "objects": [
            {"id": "shape-1", "type": "rect", "x": 12, "y": -4,
             "width": 80, "height": 40, "opacity": 0.5}
        ]}
        result = validate_scene(source)
        self.assertEqual(result["objects"][0]["width"], 80.0)
        self.assertEqual(source["objects"][0]["width"], 80)

    def test_unknown_operation_is_rejected(self):
        with self.assertRaises(SceneValidationError):
            validate_scene({"version": 1, "objects": [
                {"id": "x", "type": "python", "code": "print(1)"}
            ]})

    def test_duplicate_ids_are_rejected(self):
        item = {"id": "same", "type": "circle", "radius": 5}
        with self.assertRaises(SceneValidationError):
            validate_scene({"version": 1, "objects": [item, item]})

    def test_non_finite_and_boolean_numbers_are_rejected(self):
        for value in (float("nan"), float("inf"), True):
            with self.subTest(value=value), self.assertRaises(SceneValidationError):
                validate_scene({"version": 1, "objects": [
                    {"id": "x", "type": "circle", "radius": value}
                ]})

    def test_object_limit_is_enforced(self):
        with self.assertRaises(SceneValidationError):
            validate_scene({"version": 1, "objects": [
                {"id": str(i), "type": "circle", "radius": 1}
                for i in range(501)
            ]})

    def test_text_limit_is_enforced(self):
        with self.assertRaises(SceneValidationError):
            validate_scene({"version": 1, "objects": [
                {"id": "label", "type": "text", "text": "x" * 2001}
            ]})


if __name__ == "__main__":
    unittest.main()
