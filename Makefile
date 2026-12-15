TEST_RESOURCES_DIR = src/test/resources
UNICODE_VERSION = 16.0.0

.DEFAULT_GOAL := build

.PHONY: install-tools comments lint lint-fix format test-build test docs build install unicode-sync publish publish-local publish-check

install-tools:
	python3 -m pip install --quiet --upgrade git+https://github.com/botforge-pro/commentcensor.git

comments:
	commentcensor .

lint: comments
	./gradlew ktlintCheck
	mkdir -p build
	set -o pipefail; ./gradlew detektMain --rerun detektTest --rerun 2>&1 | tee build/detekt.log
	! grep "compiler errors found during analysis" build/detekt.log

lint-fix:
	./gradlew ktlintFormat

format: lint-fix

test:
	./gradlew test

test-build:
	./gradlew compileTestKotlin

docs:
	./gradlew dokkaGeneratePublicationHtml

build: lint test-build test docs
	./gradlew assemble

install:
	$(MAKE) install-tools
	./gradlew --version

publish:
	@test -n "$(CI)" || { echo "publish runs in the release workflow, not locally" >&2; exit 1; }
	./gradlew publishAndReleaseToMavenCentral

publish-local:
	./gradlew publishToMavenLocal -PunsignedLocalPublish

publish-check:
	./gradlew publishToMavenLocal

unicode-sync:
	python3 tools/generate-graphemes.py
	curl -sSf -o $(TEST_RESOURCES_DIR)/GraphemeBreakTest.txt \
		https://www.unicode.org/Public/$(UNICODE_VERSION)/ucd/auxiliary/GraphemeBreakTest.txt
