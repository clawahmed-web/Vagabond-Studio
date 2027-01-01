import unittest

from tools.preview_dispatch import dispatch_preview_request
from tools.preview_protocol import PreviewRequestError


class PreviewDispatchTests(unittest.TestCase):
    def setUp(self):
        self.request = {
            "version": 1,
            "scene": {"version": 1, "objects": [
                {"id": "box", "type": "rect", "x": 0, "y": 0, "width": 10, "height": 8}
            ]},
            "timeline": {"version": 1, "fps": 30, "duration": 10, "tracks": [
                {"object_id": "box", "property": "x", "keys": [
                    {"frame": 0, "value": 0}, {"frame": 30, "value": 30}
                ]}
            ]},
            "frame": 15,
        }

    def test_dispatch_returns_deterministic_interpolated_snapshot(self):
        result = dispatch_preview_request(self.request)
        self.assertEqual(result["version"], 1)
        self.assertEqual(result["frame"], 15)
        self.assertEqual(result["scene"]["objects"][0]["x"], 15.0)

    def test_dispatch_rejects_unknown_script_field(self):
        request = dict(self.request, script="raise SystemExit()")
        with self.assertRaises(PreviewRequestError):
            dispatch_preview_request(request)

    def test_dispatch_does_not_mutate_request(self):
        original = self.request["scene"]["objects"][0]["x"]
        dispatch_preview_request(self.request)
        self.assertEqual(self.request["scene"]["objects"][0]["x"], original)


if __name__ == "__main__":
    unittest.main()
