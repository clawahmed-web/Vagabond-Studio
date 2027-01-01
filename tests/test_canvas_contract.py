"""Static safety and affordance checks for the browser canvas entry point."""
from pathlib import Path
import unittest

PAGE = Path(__file__).parents[1] / "editor" / "index.html"

class CanvasContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = PAGE.read_text(encoding="utf-8")

    def test_has_no_code_authoring_required(self):
        for control in ('data-add="rect"', 'data-add="circle"', 'data-add="line"',
                        'id="properties"', 'id="save"', 'id="open"', 'id="svg"'):
            self.assertIn(control, self.source)

    def test_has_bounded_declarative_import(self):
        self.assertIn("MAX=500", self.source)
        self.assertIn("f.size>2000000", self.source)
        self.assertIn("function validate(data)", self.source)
        self.assertIn("Object.keys(o).some(k=>!keys.has(k))", self.source)
        self.assertIn('rect:["width","height"]', self.source)
        self.assertIn('circle:["radius"]', self.source)
        self.assertIn("o.id.length>80", self.source)

    def test_does_not_execute_imported_code(self):
        self.assertNotIn("eval(", self.source)
        self.assertNotIn("new Function", self.source)
        self.assertNotIn("innerHTML", self.source)
        self.assertIn('<script src="playback.js" defer></script>', self.source)
        self.assertNotIn('document.createElement("script")', self.source)
        self.assertNotIn("setAttribute(\"src\"", self.source)

    def test_supports_keyboard_delete_without_stealing_text_input(self):
        self.assertIn('e.key!=="Delete"&&e.key!=="Backspace"', self.source)
        self.assertIn('target.isContentEditable', self.source)
        self.assertIn('["INPUT","TEXTAREA","SELECT"].includes(target.tagName)', self.source)

    def test_uses_safe_dom_text_assignment(self):
        self.assertIn("n.textContent=o.text", self.source)
        self.assertIn("createElementNS", self.source)

if __name__ == "__main__":
    unittest.main()
