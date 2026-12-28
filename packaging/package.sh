#!/usr/bin/env bash
# Builds a package with its own Java for the system it runs on, in target/packages.
# Needs JDK 25 and the finished jar: run "./mvnw package" first.
set -euo pipefail
cd "$(dirname "$0")/.."

name=NonsenseGenerator
jar=$(basename target/NonSenseGenerator-*.jar)
version=${jar#NonSenseGenerator-}
version=${version%.jar}

rm -rf target/packages target/package-input
mkdir -p target/packages target/package-input
cp "target/$jar" target/package-input/

case "$(uname -s)" in
  Linux) system=linux; icon=icon.png ;;
  Darwin) system=mac; icon=icon.icns ;;
  *) system=windows; icon=icon.ico ;;
esac
case "$(uname -m)" in
  arm64 | aarch64) architecture=arm64 ;;
  *) architecture=x64 ;;
esac

jpackage --type app-image --name "$name" --app-version "$version" --icon "packaging/$icon" \
  --input target/package-input --main-jar "$jar" --dest target/packages \
  --java-options --enable-native-access=ALL-UNNAMED \
  --jlink-options "--strip-debug --no-header-files --no-man-pages --compress zip-6"

cd target/packages
archive="$name-$version-$system-$architecture"
case $system in
  linux) tar -czf "$archive.tar.gz" "$name" ;;
  mac)
    # It has no window of its own, so it should not wait in the Dock for one
    plutil -insert LSUIElement -bool true "$name.app/Contents/Info.plist"
    codesign --force --deep --sign - "$name.app"
    ditto -c -k --keepParent "$name.app" "$archive.zip" # keeps the signature intact
    ;;
  windows) 7z a -bso0 "$archive.zip" "$name" ;;
esac
ls -lh "$archive".*
