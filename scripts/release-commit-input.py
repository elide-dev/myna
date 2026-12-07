# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
"""Build a GitHub-signed commit request from the staged release files."""
import base64
import json
import os
import subprocess
import sys

branch, head, version = sys.argv[1:]
paths = subprocess.check_output(['git', 'diff', '--cached', '--name-only', '-z', head])
additions = []
for path in filter(None, os.fsdecode(paths).split('\0')):
    blob = subprocess.check_output(['git', 'show', ':' + path])
    additions.append({'path': path, 'contents': base64.b64encode(blob).decode('ascii')})

query = '''mutation($input: CreateCommitOnBranchInput!) {
  createCommitOnBranch(input: $input) {
    commit { url tree { oid } signature { isValid state } }
  }
}'''
commit = {
    'branch': {'repositoryNameWithOwner': os.environ['GITHUB_REPOSITORY'], 'branchName': branch},
    'expectedHeadOid': head,
    'message': {
        'headline': f'chore: prepare release {version}',
        'body': 'Signed-off-by: github-actions[bot] <41898282+github-actions[bot]@users.noreply.github.com>',
    },
    'fileChanges': {'additions': additions},
}
json.dump({'query': query, 'variables': {'input': commit}}, sys.stdout)
