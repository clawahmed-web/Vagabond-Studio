"""Static contract checks for no-code timeline authoring controls."""
from pathlib import Path
import unittest

PAGE = Path(__file__).parents[1] / "editor" / "index.html"

class TimelineUiContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = PAGE.read_text(encoding="utf-8")

    def test_timeline_scrubber_and_frame_readout_exist(self):
        self.assertIn('id="timelineFrame"', self.source)
        self.assertIn('id="frameValue"', self.source)
        self.assertIn('type="range"', self.source)

    def test_supported_property_selector_is_limited(self):
        for prop in ("x", "y", "rotation", "opacity"):
            self.assertIn('value="'+prop+'"', self.source)
        self.assertIn('id="timelineProperty"', self.source)

    def test_keyframe_tracks_are_bounded_and_sorted(self):
        self.assertIn('timeline.tracks.length>=500', self.source)
        self.assertIn('track.keys.length>2000', self.source)
        self.assertIn('track.keys.sort((a,b)=>a.frame-b.frame)', self.source)

    def test_exports_declarative_timeline_json(self):
        self.assertIn('id="exportTimeline"', self.source)
        self.assertIn('version:1,fps:timeline.fps,duration:timeline.duration,tracks:timeline.tracks', self.source)
        self.assertIn('vagabond-timeline.json', self.source)

    def test_does_not_claim_live_playback(self):
        self.assertIn('does not claim live playback', self.source)

    def test_deleting_object_removes_orphaned_timeline_tracks(self):
        self.assertIn("function deleteSelectedObject()", self.source)
        self.assertIn("timeline.tracks=timeline.tracks.filter(track=>track.object_id!==removed)", self.source)
        self.assertEqual(self.source.count("deleteSelectedObject()"), 3)

    def test_keyframe_limit_is_checked_before_mutating_track(self):
        add = self.source.index('track.keys.push({frame,value})')
        guard = self.source.index('if(track.keys.length>=2000)')
        self.assertLess(guard, add)
        self.assertNotIn('track.keys.pop()', self.source)

    def test_existing_keyframe_can_be_replaced_at_limit(self):
        block = self.source[self.source.index('const frame=Number($("timelineFrame").value)'):self.source.index('redrawKeyframes();say("Keyframe stored')]
        self.assertIn('if(existing){existing.value=value;}', block)
        self.assertIn('if(track.keys.length>=2000)', block)

    def test_project_save_uses_scene_and_timeline_envelope(self):
        source = (Path(__file__).parents[1] / "editor" / "index.html").read_text(encoding="utf-8")
        self.assertIn("serializeProject()", source)
        self.assertIn("projectVersion:1", source)
        self.assertIn("validateTimeline", source)

    def test_project_open_validates_before_replacing_state_and_keeps_legacy_scene_import(self):
        source = (Path(__file__).parents[1] / "editor" / "index.html").read_text(encoding="utf-8")
        self.assertIn("parseProject(JSON.parse", source)
        self.assertIn("const checkedScene=validate(data.scene),checkedTimeline=validateTimeline(data.timeline,checkedScene)", source)
        self.assertIn("const legacyScene=validate(data)", source)


    def test_legacy_scene_only_import_defaults_to_empty_timeline(self):
        source = self.source
        self.assertIn("const legacyScene=validate(data)", source)
        self.assertIn("timeline:{version:1,fps:30,duration:5,tracks:[]}", source)

    def test_project_open_assigns_validated_scene_and_timeline_together(self):
        source = self.source
        assignment = "scene=parsed.scene;timeline.tracks=parsed.timeline.tracks"
        self.assertIn(assignment, source)
        self.assertIn("const checkedScene=validate(data.scene),checkedTimeline=validateTimeline(data.timeline,checkedScene)", source)


if __name__ == "__main__":
    unittest.main()
