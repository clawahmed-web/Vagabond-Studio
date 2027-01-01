import unittest
from pathlib import Path
import re
from tools.shape_library import ShapePresetError, add_shape, available_presets, create_shape

class ShapeLibraryTests(unittest.TestCase):
    def test_stable_builtin_preset_catalog(self):
        self.assertEqual(available_presets(), ("rectangle", "circle", "line", "text"))

    def test_all_presets_produce_valid_scene_objects(self):
        for preset in available_presets():
            with self.subTest(preset=preset):
                item = create_shape(preset, "shape-" + preset)
                self.assertIn(item["type"], {"rect", "circle", "line", "text"})

    def test_geometry_and_style_overrides_are_normalized(self):
        item = create_shape("rectangle", "hero", x=12, y=24,
                            overrides={"width": 220, "height": 90, "opacity": 0.5, "rotation": 15})
        self.assertEqual((item["x"], item["y"]), (12.0, 24.0))
        self.assertEqual(item["width"], 220.0)
        self.assertEqual(item["opacity"], 0.5)

    def test_unknown_preset_and_arbitrary_code_fields_are_rejected(self):
        with self.assertRaises(ShapePresetError):
            create_shape("python", "bad")
        with self.assertRaises(ShapePresetError):
            create_shape("circle", "bad", overrides={"script": "print(1)"})

    def test_non_string_override_keys_are_rejected(self):
        with self.assertRaises(ShapePresetError):
            create_shape("circle", "circle-1", overrides={1: "invalid"})

    def test_type_incompatible_overrides_are_rejected(self):
        with self.assertRaises(ShapePresetError):
            create_shape("circle", "circle-1", overrides={"width": 100})

    def test_invalid_geometry_and_duplicate_ids_are_rejected(self):
        with self.assertRaises(ShapePresetError):
            create_shape("rectangle", "bad", overrides={"width": float("inf")})
        scene = {"version": 1, "objects": [create_shape("circle", "same")]}
        with self.assertRaises(ValueError):
            add_shape(scene, "rectangle", "same")


    def test_visible_editor_palette_matches_builtin_preset_catalog(self):
        editor = (Path(__file__).resolve().parents[1] / "editor" / "index.html").read_text(encoding="utf-8")
        buttons = re.findall(
            r'<button\s+type="button"\s+data-add="([^"]+)"\s+data-preset="([^"]+)"\s+aria-label="([^"]+)"',
            editor,
        )
        expected = (("rect", "rectangle", "Add rectangle"),
                    ("circle", "circle", "Add circle"),
                    ("line", "line", "Add line"),
                    ("text", "text", "Add text"))
        self.assertEqual(tuple(buttons), expected)
        self.assertEqual({preset for _, preset, _ in buttons}, set(available_presets()))

    def test_scene_insertion_is_immutable(self):
        source = {"version": 1, "objects": []}
        result = add_shape(source, "text", "title", overrides={"text": "Hello"})
        self.assertEqual(source["objects"], [])
        self.assertEqual(result["objects"][0]["text"], "Hello")

if __name__ == "__main__":
    unittest.main()


    def test_property_inspector_exposes_only_type_supported_controls(self):
        editor = (Path(__file__).resolve().parents[1] / "editor" / "index.html").read_text(encoding="utf-8")
        self.assertIn('data-property-for="rect line"', editor)
        self.assertIn('data-property-for="circle"', editor)
        self.assertIn('data-property-for="text"', editor)
        self.assertIn('field.hidden=!field.dataset.propertyFor.split(" ").includes(o.type)', editor)
        self.assertIn('if(k==="radius"&&o.type!=="circle")return', editor)
        self.assertIn('if(o.type!=="rect"&&o.type!=="line")return', editor)

    def test_text_inspector_updates_only_text_objects_with_bounded_content(self):
        editor = (Path(__file__).resolve().parents[1] / "editor" / "index.html").read_text(encoding="utf-8")
        self.assertIn('$("objectText").addEventListener("change"', editor)
        self.assertIn('o.type!=="text"', editor)
        self.assertIn('length>2000', editor)
