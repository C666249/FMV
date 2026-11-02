import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from cli import new_project, verify_project, validate_identity, manifest_for, REQUIRED

class FactoryTest(unittest.TestCase):
    def test_package_validation(self):
        validate_identity("Test App", "dev.personalapp.factory")
        for bad in ("example", "Com.Example.App", "a..b", "a.b;rm", "a-b.example"):
            with self.assertRaises(ValueError):
                validate_identity("Test", bad)

    def test_no_unimplemented_motion(self):
        with self.assertRaises(ValueError):
            manifest_for(("APP-AGENT-PANEL-CANDIDATE",))

    def test_generate_verify_and_detect_tampering(self):
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / "factory-demo"
            new_project("Factory Showcase", "dev.personalapp.factory.showcase", target)
            self.assertTrue(verify_project(target))
            m = json.loads((target / "source-manifest.json").read_text())
            self.assertEqual(len(m["motionAssets"]), 4)
            self.assertEqual(len(m["sources"]), 5)
            self.assertTrue(all(x["sha256"] for x in m["sources"]))
            with self.assertRaises(FileExistsError):
                new_project("Factory Showcase", "dev.personalapp.factory.showcase", target)
            path = target / m["sources"][0]["path"]
            path.write_text(path.read_text()+"\n// tampered")
            with self.assertRaisesRegex(ValueError, "mismatch"):
                verify_project(target)

    def test_project_ci_and_privacy_guards(self):
        with tempfile.TemporaryDirectory() as tmp:
            target = Path(tmp) / "buildable"
            new_project("My Project", "dev.example.myapp", target)
            self.assertIn(":app:assembleBetaDebug", (target / ".github/workflows/android.yml").read_text())
            self.assertIn("*.jks", (target / ".gitignore").read_text())
            self.assertIn("dev.example.myapp.beta", (target / "README.md").read_text())
            self.assertIn("source-manifest.json", (target / "AGENTS.md").read_text())

    def test_reject_partial_starter(self):
        with tempfile.TemporaryDirectory() as tmp:
            with self.assertRaises(ValueError):
                new_project("Bad", "dev.test.factory", Path(tmp)/"bad", REQUIRED[:1])

if __name__ == "__main__":
    unittest.main()
