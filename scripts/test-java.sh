#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
build="$(mktemp -d)"
trap 'rm -rf "$build"' EXIT
mapfile -d '' sources < <(find "$root/java/dataguard/src" -name '*.java' -print0)
javac --release 17 -Xlint:all -Werror -d "$build" "${sources[@]}"
java -cp "$build" com.qfortera.dataguard.ContractSmoke "$root/contracts/dataguard-v1.tsv"
