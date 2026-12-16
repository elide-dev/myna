#!/bin/sh
# Copyright the Myna contributors.
# SPDX-License-Identifier: Apache-2.0 OR MIT
set -eu

# A mirror can change between fetching InRelease and Packages. Restart the
# complete update so apt checks the new indexes against fresh signed metadata.
for delay in 10 30 60 stop; do
  if apt-get -o APT::Update::Error-Mode=any update; then
    exec apt-get -o Acquire::Retries=3 install -y --no-install-recommends "$@"
  fi
  if [ "$delay" = stop ]; then exit 1; fi
  sleep "$delay"
done
