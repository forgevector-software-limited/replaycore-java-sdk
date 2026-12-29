#!/usr/bin/env python3
# Copyright (c) ForgeVector Software Limited. Author: ForgeVector Software Limited.
"""Keep this public repository's history clean.

A squash merge uses the pull request title and body as the commit message, so
both are checked, as is every commit in the pull request:

- author and committer are the company identity (GitHub's own committer is
  accepted for commits GitHub makes);
- no Co-Authored-By trailers and no AI-tool wording;
- no internal host or customer names, no IPv4 addresses, and no e-mail address
  other than the company's.

Reads git and the event file only; it needs no token. Exit 1 lists every finding
without echoing the offending text beyond the rule it broke.
"""
import json
import os
import re
import subprocess
import sys

COMPANY = ("ForgeVector Software Limited", "engineering@forgevector.co.uk")
GITHUB_COMMITTER = ("GitHub", "noreply@github.com")
ALLOWED_EMAIL_DOMAINS = ("forgevector.co.uk", "replaycore.com")

RULES = [
    ("Co-Authored-By trailer", re.compile(r"(?im)^\s*co-authored-by\s*:")),
    ("AI-tool wording", re.compile(
        r"(?i)\b(claude|anthropic|codex|openai|chatgpt|gpt-?[345]\w*|grok|copilot|gemini|llm)\b"
        r"|generated with|🤖")),
    ("internal host name", re.compile(
        r"(?i)\b(miami|ovh|replaycore-1|rc-ci|rc-remote|uk-2|rc-miami[\w-]*|silex)\b")),
    ("IPv4 address", re.compile(r"\b(?:\d{1,3}\.){3}\d{1,3}\b")),
]
EMAIL = re.compile(r"[\w.+-]+@([\w-]+(?:\.[\w-]+)+)")


def text_findings(where, text):
    found = []
    for name, rule in RULES:
        if rule.search(text or ""):
            found.append(f"{where}: {name}")
    for m in EMAIL.finditer(text or ""):
        domain = m.group(1).lower()
        if not any(domain == d or domain.endswith("." + d) for d in ALLOWED_EMAIL_DOMAINS):
            found.append(f"{where}: e-mail address outside the company domains")
            break
    return found


def commits(base, head):
    out = subprocess.run(
        ["git", "log", "--format=%H%x1f%an%x1f%ae%x1f%cn%x1f%ce%x1f%B%x1e", f"{base}..{head}"],
        check=True, capture_output=True, text=True).stdout
    for rec in out.split("\x1e"):
        rec = rec.strip("\n")
        if not rec:
            continue
        sha, an, ae, cn, ce, body = rec.split("\x1f", 5)
        yield sha, (an, ae), (cn, ce), body


def check(event, base, head):
    findings = []
    pr = event.get("pull_request") or {}
    findings += text_findings("pull request title", pr.get("title", ""))
    findings += text_findings("pull request body", pr.get("body", "") or "")
    for sha, author, committer, body in commits(base, head):
        short = sha[:8]
        if author != COMPANY:
            findings.append(f"commit {short}: author is not the company identity")
        if committer not in (COMPANY, GITHUB_COMMITTER):
            findings.append(f"commit {short}: committer is not the company identity")
        findings += text_findings(f"commit {short} message", body)
    return findings


def main():
    with open(os.environ["GITHUB_EVENT_PATH"], encoding="utf-8") as fh:
        event = json.load(fh)
    pr = event.get("pull_request")
    if not pr:
        print("commit-hygiene: not a pull request, nothing to check")
        return 0
    findings = check(event, pr["base"]["sha"], pr["head"]["sha"])
    if findings:
        print("commit-hygiene: FAIL")
        for f in findings:
            print("  - " + f)
        print("Fix the commit (author: ForgeVector Software Limited <engineering@forgevector.co.uk>), "
              "the title or the body, then push again.")
        return 1
    print("commit-hygiene: OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
