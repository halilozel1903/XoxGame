#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

cell() { TAP_WAIT=1 tap "Row $1, column $2, empty"; }

launch
cell 2 2
cell 1 1
cell 3 1
shot turn "Next: O"

cell 1 3
cell 1 2
cell 3 2
cell 2 1
cell 3 3
cell 2 3
shot win "X has three in a row."
tap "Show board"
shot board "1 win"

adb shell cmd uimode night yes
sleep 4
shot dark "Winner: X"
