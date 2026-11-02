import sys
import unittest
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from audit_release import parse_badging
class ApkAuditTest(unittest.TestCase):
    def test_valid_badging(self):
        info = parse_badging("package: name='dev.personalapp.factory.showcase.beta' versionCode='1' versionName='0.1.0-beta' compileSdkVersion='35'")
        self.assertEqual(info["packageName"], "dev.personalapp.factory.showcase.beta")
        self.assertEqual(info["versionCode"], 1)
    def test_bad_badging(self):
        with self.assertRaises(ValueError):
            parse_badging("malformed package output")
