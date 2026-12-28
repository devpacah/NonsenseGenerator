#!/usr/bin/env bash
# Runs the application in Docker for one person at this computer. It stops with Quit in the page, when
# the page is closed, or with Ctrl+C, and then the container and the image are removed.
set -euo pipefail
cd "$(dirname "$0")"

image=nonsense-generator-personal
url=http://localhost:8080
trap 'docker rm -f "$image" >/dev/null 2>&1 || true; docker image rm -f "$image" >/dev/null 2>&1 || true; echo "Stopped and removed."' EXIT

docker build -t "$image" .

open_browser() {
  for _ in $(seq 60); do
    if curl -sf -o /dev/null "$url/app/name"; then
      if command -v xdg-open >/dev/null; then xdg-open "$url"; elif command -v open >/dev/null; then open "$url"; fi
      return
    fi
    sleep 1
  done
}
open_browser >/dev/null 2>&1 &

# The port is only open to this computer
docker run --rm --name "$image" -p 127.0.0.1:8080:8080 \
  -e APP_PERSONAL=true -e APP_BROWSER=false -e SERVER_ADDRESS=0.0.0.0 -e GOOGLE_API_KEY "$image" || true
