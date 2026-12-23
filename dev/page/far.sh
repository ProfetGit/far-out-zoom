#!/bin/sh
# The "far mobs" page clip: the middle of fop_far_off (left) beside the middle of fop_far_on (right), same camera and frames.
O="$(cd "$(dirname "$0")/../../../.." && pwd)/media/Showcase/out"
mkdir -p "$O/fop_far"
ffmpeg -v error -y -i "$O/fop_far_off/fop_far_off.mp4" -i "$O/fop_far_on/fop_far_on.mp4" -filter_complex \
  "[0:v]crop=800:900:560:170,scale=960:1080:flags=lanczos[a];[1:v]crop=800:900:560:170,scale=960:1080:flags=lanczos[b];[a][b]hstack,drawbox=x=955:y=0:w=10:h=1080:color=0x16060F:t=fill" \
  -an -c:v libx264 -crf 12 -preset fast "$O/fop_far/fop_far.mp4"
