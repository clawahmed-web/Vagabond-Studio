import unittest

from tools.preview_protocol import PreviewRequestError, validate_preview_request


class PreviewProtocolTests(unittest.TestCase):
    def setUp(self):
        self.request = {
            "version": 1,
            "scene": {"version": 1, "objects": [
                {"id": "shape-1", "type": "rect", "x": 0, "y": 0, "width": 20, "height": 10}
            ]},
            "timeline": {"version": 1, "fps": 30, "duration": 10, "tracks": []},
            "frame": 12,
        }

    def test_valid_request_is_normalized(self):
        result = validate_preview_request(self.request)
        self.assertEqual(result["frame"], 12)
        self.assertEqual(result["scene"]["objects"][0]["id"], "shape-1")

    def test_unknown_request_field_is_rejected(self):
        request = dict(self.request, script="print('unsafe')")
        with self.assertRaises(PreviewRequestError):
            validate_preview_request(request)

    def test_boolean_and_out_of_duration_frames_are_rejected(self):
        for frame in (True, 301, -1, 1_000_001):
            with self.subTest(frame=frame):
                with self.assertRaises(PreviewRequestError):
                    validate_preview_request(dict(self.request, frame=frame))


if __name__ == "__main__":
    unittest.main()
