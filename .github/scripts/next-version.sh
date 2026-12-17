#!/usr/bin/env bash
# Works out the next release from the commits since the last v* tag.
#
#   feat!: / fix!: / "BREAKING CHANGE" in a body -> major
#   feat:                                         -> minor
#   fix:                                          -> patch
#   refactor: / chore: / anything else            -> no release
#
# Prints key=value lines (for $GITHUB_OUTPUT): last_tag, bump, version.
# version is empty when there is nothing to release.
# Writes the release notes to the file given as $1 (default: release-notes.md).
set -euo pipefail

notes_file="${1:-release-notes.md}"

last_tag=$(git describe --tags --abbrev=0 --match 'v*' 2>/dev/null || true)
if [[ -n "$last_tag" ]]; then
  range="$last_tag..HEAD"
  last_version="${last_tag#v}"
else
  range="HEAD"
  last_version="0.0.0"
fi

subject_re='^(feat|fix|refactor|chore)(\([^)]+\))?(!)?: (.+)$'
level=0 # 0 none, 1 patch, 2 minor, 3 major
features=()
fixes=()

# One record per commit, separated by the ASCII record separator.
while IFS= read -r -d $'\x1e' message; do
  message="${message#$'\n'}"
  subject="${message%%$'\n'*}"
  [[ -z "$subject" ]] && continue
  [[ "$subject" =~ $subject_re ]] || continue
  type="${BASH_REMATCH[1]}"
  breaking="${BASH_REMATCH[3]}"
  text="${BASH_REMATCH[4]}"

  if [[ -n "$breaking" ]] || grep -q '^BREAKING CHANGE' <<<"$message"; then
    level=3
  fi
  case "$type" in
    feat) ((level < 2)) && level=2; features+=("$text") ;;
    fix)  ((level < 1)) && level=1; fixes+=("$text") ;;
  esac
done < <(git log --format='%B%x1e' "$range")

IFS=. read -r major minor patch <<<"$last_version"
case $level in
  3) bump=major; version="$((major + 1)).0.0" ;;
  2) bump=minor; version="$major.$((minor + 1)).0" ;;
  1) bump=patch; version="$major.$minor.$((patch + 1))" ;;
  *) bump=none;  version="" ;;
esac

{
  if ((${#features[@]})); then
    echo "### Features"
    printf -- '- %s\n' "${features[@]}"
    echo
  fi
  if ((${#fixes[@]})); then
    echo "### Fixes"
    printf -- '- %s\n' "${fixes[@]}"
  fi
} >"$notes_file"

echo "last_tag=$last_tag"
echo "bump=$bump"
echo "version=$version"
