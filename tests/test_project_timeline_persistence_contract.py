from pathlib import Path
import unittest

SOURCE = Path(__file__).parents[1] / "editor" / "index.html"

class ProjectTimelinePersistenceContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = SOURCE.read_text(encoding="utf-8")

    def test_project_export_contains_scene_and_timeline(self):
        self.assertIn('JSON.stringify({projectVersion:1,scene,timeline}', self.source)

    def test_open_supports_legacy_scene_projects(self):
        self.assertIn('else{scene=validate(data);timeline.tracks=[];}', self.source)

    def test_open_bounds_timeline_tracks_and_keys(self):
        self.assertIn('parsedTimeline.tracks.length>500', self.source)
        self.assertIn('t.keys.length>2000', self.source)

    def test_open_checks_track_references_and_properties(self):
        self.assertIn('ids.has(t.object_id)', self.source)
        self.assertIn('["x","y","rotation","opacity"].includes(t.property)', self.source)

    def test_open_rejects_non_finite_and_out_of_range_keys(self):
        self.assertIn('!Number.isFinite(key.value)', self.source)
        self.assertIn('key.frame>150', self.source)

if __name__ == "__main__":
    unittest.main()
