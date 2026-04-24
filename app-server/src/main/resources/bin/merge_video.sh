#!/bin/bash

echo $1
echo $2

cd $1
ffmpeg -i index.m3u8 -c copy $2