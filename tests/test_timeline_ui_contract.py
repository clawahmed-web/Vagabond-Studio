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
        self.assertIn('track.keys.length>=2000', self.source)
        self.assertIn('track.keys.sort((a,b)=>a.frame-b.frame)', self.source)

    def test_keyframe_limit_rejects_before_mutating_existing_track(self):
        guard = "if(!existing&&track.keys.length>=2000){say(\"Keyframe limit reached.\");return;}"
        mutation = "if(existing)existing.value=value;else track.keys.push({frame,value});"
        self.assertIn(guard, self.source)
        self.assertIn(mutation, self.source)
        self.assertLess(self.source.index(guard), self.source.index(mutation))
        self.assertNotIn("track.keys.pop()", self.source)

    def test_keyframe_can_be_removed_at_current_frame(self):
        self.assertIn('id="removeKeyframe"', self.source)
        self.assertIn('$("removeKeyframe").addEventListener("click"', self.source)
        self.assertIn('track.keys.splice(index,1)', self.source)
        self.assertIn('if(!track.keys.length)timeline.tracks=timeline.tracks.filter(t=>t!==track)', self.source)
        self.assertIn('No keyframe exists at the current frame.', self.source)

    def test_new_scene_clears_timeline_tracks(self):
        self.assertIn("timeline.tracks=[];redrawKeyframes();", self.source)
        self.assertIn('say("New scene. Timeline cleared.")', self.source)

    def test_opening_scene_clears_stale_timeline_tracks(self):
        self.assertIn("parsedTimeline={version:1,fps:timeline.fps,duration:timeline.duration,tracks:[]}", self.source)
        self.assertIn("timeline.tracks=parsedTimeline.tracks", self.source)
        self.assertIn('say("Project opened. "+scene.objects.length+" objects, "+timeline.tracks.length+" timeline tracks.")', self.source)

    def test_legacy_scene_import_starts_with_empty_timeline(self):
        self.assertIn('else{parsedScene=validate(data);parsedTimeline={version:1,fps:timeline.fps,duration:timeline.duration,tracks:[]};}', self.source)

    def test_project_file_size_limit_remains_enforced(self):
        self.assertIn('if(f.size>2000000)', self.source)

    def test_exports_declarative_timeline_json(self):
        self.assertIn('id="exportTimeline"', self.source)
        self.assertIn('version:1,fps:timeline.fps,duration:timeline.duration,tracks:timeline.tracks', self.source)
        self.assertIn('vagabond-timeline.json', self.source)

    def test_project_export_contains_scene_and_timeline(self):
        self.assertIn('format:"vagabond-project",version:1,scene,timeline', self.source)
        self.assertIn('function validateProject(data)', self.source)
        self.assertIn('const parsedTimeline=validateTimeline(data.timeline,parsedScene)', self.source)

    def test_project_open_validates_before_replacing_current_state(self):
        self.assertIn('const project=validateProject(data);parsedScene=project.scene;parsedTimeline=project.timeline;', self.source)
        self.assertLess(self.source.index('const project=validateProject(data)'), self.source.index('scene=parsedScene;timeline.fps=parsedTimeline.fps;'))

    def test_timeline_rejects_orphaned_duplicate_and_out_of_range_keys(self):
        self.assertIn('!ids.has(track.object_id)', self.source)
        self.assertIn('seen.has(identity)', self.source)
        self.assertIn('frames.has(key.frame)', self.source)
        self.assertIn('key.frame>150', self.source)

    def test_scrubber_previews_interpolated_timeline_frame_without_mutating_scene(self):
        self.assertIn("function renderFrame(frame)", self.source)
        self.assertIn("const snapshot={version:scene.version,objects:scene.objects.map(o=>({...o}))}", self.source)
        self.assertIn("value=left.value+(next.value-left.value)*ratio", self.source)
        self.assertIn("render(snapshot)", self.source)
        self.assertIn("renderFrame(frame)", self.source)

    def test_does_not_claim_live_playback(self):
        self.assertIn('does not claim live playback', self.source)

    def test_playback_controls_are_bounded_and_pause_when_hidden(self):
        playback = (Path(__file__).parents[1] / "editor" / "playback.js").read_text(encoding="utf-8")
        for control in ("playTimeline", "pauseTimeline", "stopTimeline"):
            self.assertIn(control, playback)
        self.assertIn("requestAnimationFrame(tick)", playback)
        self.assertIn("cancelAnimationFrame(request)", playback)
        self.assertIn("Number(frame.max)", playback)
        self.assertIn("document.hidden", playback)
        self.assertIn('src="playback.js"', self.source)
        self.assertIn("Python bridge is not connected", playback)

    def test_deleting_object_removes_orphaned_timeline_tracks(self):
        self.assertIn("function deleteSelectedObject()", self.source)
        self.assertIn("timeline.tracks=timeline.tracks.filter(track=>track.object_id!==removed)", self.source)
        self.assertEqual(self.source.count("deleteSelectedObject()"), 3)

if __name__ == "__main__":
    unittest.main()
