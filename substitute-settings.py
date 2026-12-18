#! /usr/bin/env python3

# Copyright 2026 CodeMatters, Lda.
#
# Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
# except in compliance with the License. You may obtain a copy of the License at
#
# https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software distributed under
# the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
# either express or implied. See the License for the specific language governing permissions
# and limitations under the License.

# This script is overrides the `settings.gradle.kts` file with the versions of
# Spine dependencies supplied via the environment variables.
# See `settings.gradle.kts.template` for the names of
# the environment variables.

import os

with open("./settings.gradle.kts.template") as template_file:
    template = template_file.read()

text = os.path.expandvars(template)

with open("./settings.gradle.kts", "w") as settings_file:
    settings_file.write(text)
