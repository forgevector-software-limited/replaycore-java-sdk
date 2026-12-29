#!/usr/bin/env python3
# Copyright (c) ForgeVector Software Limited. Author: ForgeVector Software Limited.
"""Unit tests for commit-hygiene.py (no network, a throwaway git repository)."""
import importlib.util
import os
import subprocess
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("hygiene", os.path.join(HERE, "commit-hygiene.py"))
hygiene = importlib.util.module_from_spec(spec)
spec.loader.exec_module(hygiene)


def git(cwd, *args, env=None):
    return subprocess.run(["git", *args], cwd=cwd, check=True, capture_output=True, text=True, env=env).stdout.strip()


class TextRules(unittest.TestCase):
    def test_clean_text_passes(self):
        self.assertEqual(hygiene.text_findings("t", "Plugin API 1.5 sync; v1.8.0 for Minecraft 1.21.11"), [])
        self.assertEqual(hygiene.text_findings("t", "Contact engineering@forgevector.co.uk"), [])

    def test_each_rule(self):
        cases = {
            "Co-Authored-By: Someone <a@b.c>": "Co-Authored-By trailer",
            "co-authored-by: x": "Co-Authored-By trailer",
            "Written by Claude": "AI-tool wording",
            "🤖 Generated with a tool": "AI-tool wording",
            "Runs on the Miami runner": "internal host name",
            "deploy to OVH": "internal host name",
            "rc-ci runner": "internal host name",
            "host 37.187.27.76": "IPv4 address",
        }
        for text, rule in cases.items():
            self.assertIn(f"t: {rule}", hygiene.text_findings("t", text), text)

    def test_personal_email(self):
        self.assertIn("t: e-mail address outside the company domains",
                      hygiene.text_findings("t", "ping someone@gmail.com"))


class Commits(unittest.TestCase):
    def setUp(self):
        self.dir = tempfile.mkdtemp()
        git(self.dir, "init", "-q")
        self.env = dict(os.environ, GIT_AUTHOR_NAME=hygiene.COMPANY[0], GIT_AUTHOR_EMAIL=hygiene.COMPANY[1],
                        GIT_COMMITTER_NAME=hygiene.COMPANY[0], GIT_COMMITTER_EMAIL=hygiene.COMPANY[1])
        git(self.dir, "commit", "-q", "--allow-empty", "-m", "base", env=self.env)
        self.base = git(self.dir, "rev-parse", "HEAD")

    def run_check(self, title="Clean title", body="Clean body"):
        cwd = os.getcwd()
        os.chdir(self.dir)
        try:
            return hygiene.check({"pull_request": {"title": title, "body": body}}, self.base, "HEAD")
        finally:
            os.chdir(cwd)

    def test_clean_pull_request(self):
        git(self.dir, "commit", "-q", "--allow-empty", "-m", "Add a client call", env=self.env)
        self.assertEqual(self.run_check(), [])

    def test_wrong_author_and_trailer(self):
        env = dict(self.env, GIT_AUTHOR_NAME="Someone", GIT_AUTHOR_EMAIL="someone@example.org")
        git(self.dir, "commit", "-q", "--allow-empty", "-m", "Change\n\nCo-Authored-By: Bot <bot@example.org>", env=env)
        found = self.run_check()
        self.assertTrue(any("author is not the company identity" in f for f in found), found)
        self.assertTrue(any("Co-Authored-By trailer" in f for f in found), found)

    def test_pull_request_body_is_checked(self):
        git(self.dir, "commit", "-q", "--allow-empty", "-m", "Fine", env=self.env)
        found = self.run_check(body="Tested on the OVH host")
        self.assertEqual(found, ["pull request body: internal host name"])


if __name__ == "__main__":
    unittest.main()
