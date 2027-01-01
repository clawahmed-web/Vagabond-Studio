import unittest
from tools.timeline_model import TimelineValidationError, sample_track, validate_timeline

SCENE = {"version": 1, "objects": [{"id": "shape-1", "type": "rect"}]}

class TimelineTests(unittest.TestCase):
    def test_linear_sampling_and_upper_endpoint_clamping(self):
        raw = {"version": 1, "fps": 30, "duration": 2, "tracks": [{"object_id": "shape-1", "property": "x", "keys": [{"frame": 0, "value": 0}, {"frame": 30, "value": 60}]}]}
        track = validate_timeline(raw, SCENE)["tracks"][0]
        self.assertEqual(sample_track(track, 15), 30)
        with self.assertRaises(TimelineValidationError):
            sample_track(track, -1)
        self.assertEqual(sample_track(track, 99), 60)

    def test_rejects_unknown_target_and_property(self):
        for oid, prop in (("missing", "x"), ("shape-1", "python")):
            raw = {"version": 1, "fps": 24, "duration": 1, "tracks": [{"object_id": oid, "property": prop, "keys": [{"frame": 0, "value": 1}]}]}
            with self.assertRaises(TimelineValidationError):
                validate_timeline(raw, SCENE)

    def test_rejects_duplicate_tracks_and_unsorted_frames(self):
        track = {"object_id": "shape-1", "property": "x", "keys": [{"frame": 2, "value": 1}, {"frame": 1, "value": 2}]}
        raw = {"version": 1, "fps": 24, "duration": 1, "tracks": [track]}
        with self.assertRaises(TimelineValidationError):
            validate_timeline(raw, SCENE)
        raw["tracks"] = [dict(track, keys=[{"frame": 0, "value": 0}])] * 2
        with self.assertRaises(TimelineValidationError):
            validate_timeline(raw, SCENE)

    def test_rejects_nonfinite_and_invalid_opacity(self):
        for value in (float("nan"), float("inf"), 1.1):
            raw = {"version": 1, "fps": 24, "duration": 1, "tracks": [{"object_id": "shape-1", "property": "opacity", "keys": [{"frame": 0, "value": value}]}]}
            with self.assertRaises(TimelineValidationError):
                validate_timeline(raw, SCENE)

    def test_sample_track_rejects_invalid_frame_values(self):
        track = {"keys": [{"frame": 0, "value": 0.0}, {"frame": 10, "value": 10.0}]}
        for frame in (True, float("nan"), float("inf"), "5", -1, 1_000_001):
            with self.subTest(frame=frame):
                with self.assertRaises(TimelineValidationError):
                    sample_track(track, frame)

    def test_sample_track_rejects_malformed_keys(self):
        for track in ({}, {"keys": []}, {"keys": [None]}, {"keys": [{"frame": 0, "value": 0}, {"frame": 0, "value": 1}]}):
            with self.subTest(track=track):
                with self.assertRaises(TimelineValidationError):
                    sample_track(track, 0)

    def test_sample_track_rejects_keyframes_above_frame_budget(self):
        track = {"keys": [{"frame": 0, "value": 0.0}, {"frame": 1_000_001, "value": 1.0}]}
        with self.assertRaisesRegex(TimelineValidationError, "within the frame budget"):
            sample_track(track, 0)

    def test_rejects_unknown_fields_and_duration_overflow(self):
        raw = {"version": 1, "fps": 24, "duration": 3601, "tracks": [], "script": "unsafe"}
        with self.assertRaises(TimelineValidationError):
            validate_timeline(raw, SCENE)

if __name__ == "__main__":
    unittest.main()

class SampleTrackValueGuardTests(unittest.TestCase):
    def test_rejects_non_numeric_or_non_finite_sample_key_values(self):
        for value in (True, "1", float("nan"), float("inf"), float("-inf")):
            with self.subTest(value=value):
                track = {"keys": [{"frame": 0, "value": value}]}
                with self.assertRaises(TimelineValidationError):
                    sample_track(track, 0)
