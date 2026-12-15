# Release artifacts and verification

Myna's own code is available under **Apache-2.0 OR MIT**, at the recipient's option. New source archives, portable SDK builds, JAR resources, and container images carry the license texts. Third-party packages retain their own terms; see [THIRD_PARTY.md](../THIRD_PARTY.md).

## Release process

1. Release Please opens a release PR as `roboelide[bot]`. The workflow synchronizes the Elide, Maven and generator versions, regenerates versioned golden outputs, and refreshes the workspace and fuzz lockfiles on that branch. If GitHub requests approval to run checks on the automation commit, select **Approve workflows to run**. CI checks the release manifest against the package versions. Merge after the required checks and review.
2. The shared workflow signs an annotated `v<version>` tag as `elidebot <elidebot@elide.dev>` using the approved release signing fingerprint. It verifies the tag locally and with GitHub, then creates a draft release. Version tags are immutable.
3. The release run packages the same commit, generates checksums and a source SBOM, and attests the archives. A separate OIDC signer produces an OpenPGP signature for every download. The workflow attaches the originals, detached signatures and public key to the draft. Manual artifact builds retain their outputs in Actions.
4. The workflow waits for main CI and tag container publication, verifies each download against the original build and its OpenPGP and Sigstore signatures, then publishes the draft. Linux symbol uploads are advisory. Failed uploads retain their sidecars for recovery. Historical releases keep their existing signers and verification instructions.

The Docker release job smoke-tests each image before publication, records BuildKit provenance, scans the immutable pushed digest, and attaches signed provenance and SBOM attestations to that digest. Source and image inventories are distinct: the source SBOM covers first-party declared dependencies, including development/build dependencies; vendored benchmark submodules and generated build trees are excluded. Inherited workspace license declarations are resolved from Cargo metadata; this does not alter dependency licenses or claim license conclusions. An image SBOM inventories detected packages in that image and cannot prove that every statically linked component was identified.

The release downloads also retain the original Sigstore provenance bundle
(`myna-provenance.sigstore.json`) and its signed in-toto DSSE envelope as a single
JSON line (`myna-provenance.intoto.jsonl`). The latter makes provenance discoverable
to clients such as Scorecard; use the full bundle for offline signature verification.
These describe only the archives built by that release workflow.

## Recovering an incomplete release PR

If the manifest advances but the POM, lockfiles or golden files still carry the
previous version, run **Signed release** on the latest protected `main` revision.
After Release Please succeeds without creating a release, the workflow looks
for the open bot PR even when Release Please made no changes. It regenerates
from the trusted base and verifies an unchanged tree without adding a commit.
If the checkout is stale, use a new run on current `main`. Approve any pending
CI workflows on the resulting commit before reviewing it for merge.

## Consumer verification

Check checksums before using downloaded files. For artifacts produced by the provenance workflow:

```sh
gh attestation verify myna-values-VERSION.tar.gz --repo elide-dev/myna
gh attestation verify myna-source-VERSION.tar.gz --repo elide-dev/myna
gh attestation verify myna-values-VERSION.tar.gz --repo elide-dev/myna --bundle myna-provenance.sigstore.json
gh attestation verify oci://ghcr.io/elide-dev/myna@sha256:DIGEST --repo elide-dev/myna
```

For releases produced by the OpenPGP asset signer, each download has a matching
`.asc` file. The default Elide asset certificate has primary fingerprint
`12B8007E85461C7EA428671B0FE294584DFBBB97` and signing subkey fingerprint
`82F3BA0161EDF78363D1536221359F95B8A56EE3`. From a trusted checkout, import
the [public asset certificate](releases/keys/default-asset.asc) and verify a download:

```sh
gpg --import docs/releases/keys/default-asset.asc
gpg --verify myna-values-VERSION.tar.gz.asc myna-values-VERSION.tar.gz
```

Each signed download also has a keyless Sigstore bundle. To verify the SDK
from this pilot, use the released filename and pinned signing workflow:

```sh
cosign verify-blob --bundle myna-values-VERSION.tar.gz.sigstore.json \
  --certificate-oidc-issuer https://token.actions.githubusercontent.com \
  --certificate-identity https://github.com/elide-dev/build-infra/.github/workflows/sign-release-assets.yml@b92090c2407487ab5571c1bf8a6e4993fa4efb12 \
  --certificate-github-workflow-repository elide-dev/myna myna-values-VERSION.tar.gz
```

Verify the attestation's source revision, workflow identity, and artifact digest against the intended release. A signature alone is not an assertion that a build was audited or vulnerability-free. Do not substitute a similarly named manual-run artifact for the published release asset.

The OpenPGP pilot tagger is `elidebot <elidebot@elide.dev>`.
Its [public tag certificate](releases/keys/default-tag.asc) has primary fingerprint
`5963F3ABF31F7D61328722C08BF9C806D60A9F2D` and signing subkey fingerprint
`E033D4CB269A8E8D523DC35D0F9E8E3EC7BA7C53`. Import the certificate from
a trusted checkout and run `git verify-tag vVERSION`. GitHub must also verify
the tag before the release workflow creates the draft.

Early release tags use X.509 signatures. The public certificate and chain travel with the signed tag; verify them with a trusted S/MIME verifier such as [smimesign](https://github.com/github/smimesign):

```sh
git fetch origin tag v0.9.1
git -c gpg.format=x509 -c gpg.x509.program=smimesign verify-tag v0.9.1
```

For v0.9.1 the signer certificate ID is `8db2725ec24ba177cd2adef718a9da68f0785972`. From v0.12.0 through v0.13.0, tags are signed with the OpenPGP key `15FAB722A29D5AD20917A0C50A11B04C1623040F` (see [0.12.0](releases/0.12.0.md)). From v0.14.0 through v0.23.1, tags were signed with the OpenPGP key `A166AC62F6DE8C63732277731D5903AF4582BCF4` (Sam Gammon, registered on the maintainer's GitHub account, so GitHub marks the tags Verified). Verify with `git verify-tag` against the fingerprint for the tag's version. Validate both certificate trust and the intended release identity; simply extracting a certificate from an untrusted tag does not establish trust. Later signer changes must be documented in a reviewed release change. Signing private keys stay with the authorized signer, never on the public distribution service. CI artifact attestations instead use short-lived Sigstore signing identities: `gh attestation verify` obtains the public verification material and checks the signed bundle against the named repository. The source archive and SDK have their own signed artifact digests; a tag signature alone does not authenticate an arbitrary binary download.

The GitHub-generated source archive and the workflow's attested `git archive` asset are separate byte streams with separate checksums. Existing v0.7.2 SDK bytes and hashes remain unchanged; CI provenance is not retroactively claimed for that locally packaged artifact. Its license texts and recovered Linux/macOS symbol receipts are attached to the release. Later CI-built releases use the provenance workflow above.

## Symbols and recovery

See [operations](operations.md) for the managed staging connection. Build IDs/UUIDs must be nonempty and match the executable and sidecar. One identity must also name exactly one sidecar: the macOS LLVM applicator binds its UUID to its debug information (see [operations](operations.md)), so a `debuginfo_conflict` (HTTP 409) means different bytes were built under an already published identity and must not be retried or overridden. Native Image on macOS supplies method symbols rather than full source DWARF.

The publisher retries transient failures only for replayable reads, content-addressed uploads, and symbol publication. It retains each successful receipt immediately. To recover a failed publication without rebuilding, download the original workflow's artifact, verify its source commit and platform, and run:

```sh
python3 scripts/publish-symbols.py --revision FULL_SOURCE_COMMIT --target linux-x86_64 path/to/symbols/*.debug
```

Use `darwin-arm64` and `.dsym` files for macOS. Preserve the original artifact bytes; never relabel a newly built binary as an earlier release's symbols. Credentials come from the authorized environment and must not appear in receipts, logs, or source control.
