#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
HARNESS_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
TEMPLATE_DIR="$HARNESS_ROOT/template"

usage() {
    echo "Usage: $0 <project-name> <base-package> [target-dir]"
    echo "Example: $0 order-service com.acme.orders ../order-service"
    exit 1
}

if [ "$#" -lt 2 ] || [ "$#" -gt 3 ]; then
    usage
fi

PROJECT_NAME="$1"
BASE_PACKAGE="$2"
DEST_DIR="${3:-$HARNESS_ROOT/../$PROJECT_NAME}"

# Validate project name (valid Maven artifactId / directory name)
if ! [[ "$PROJECT_NAME" =~ ^[a-z][a-z0-9-]*$ ]]; then
    echo "ERROR: project-name must match ^[a-z][a-z0-9-]*$ (e.g., order-service)"
    exit 1
fi

# Validate Java base package (at least two segments, e.g., com.acme.orders)
if ! [[ "$BASE_PACKAGE" =~ ^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$ ]]; then
    echo "ERROR: base-package must be a valid Java package (e.g., com.acme.orders)"
    exit 1
fi

if [ ! -d "$TEMPLATE_DIR" ]; then
    echo "ERROR: Template directory not found at $TEMPLATE_DIR"
    exit 1
fi

if [ -e "$DEST_DIR" ] && [ -n "$(ls -A "$DEST_DIR" 2>/dev/null || true)" ]; then
    echo "ERROR: Target directory '$DEST_DIR' already exists and is not empty."
    exit 1
fi

echo "==> Creating new Java project '$PROJECT_NAME' ($BASE_PACKAGE) in '$DEST_DIR'..."
mkdir -p "$DEST_DIR"
DEST_DIR="$(cd "$DEST_DIR" && pwd)"

# Copy template including hidden files (.devcontainer, .githooks, .github, .mvn)
cp -a "$TEMPLATE_DIR/." "$DEST_DIR/"
rm -rf "$DEST_DIR/target" "$DEST_DIR/.git"
rm -f "$DEST_DIR/HELP.md"

# Update Maven coordinates and Java package references
GROUP_ID="${BASE_PACKAGE%.*}"
sed -i "s|<groupId>com.harness</groupId>|<groupId>${GROUP_ID}</groupId>|g" "$DEST_DIR/pom.xml"
sed -i "s|<artifactId>template</artifactId>|<artifactId>${PROJECT_NAME}</artifactId>|g" "$DEST_DIR/pom.xml"

find "$DEST_DIR" -type f \( -name "*.java" -o -name "*.xml" -o -name "*.md" \) \
    -exec sed -i "s|com\.harness\.template|${BASE_PACKAGE}|g" {} +

# Relocate Java source and test directories to match new base package
PKG_PATH="${BASE_PACKAGE//./\/}"
for SRC_ROOT in "$DEST_DIR/src/main/java" "$DEST_DIR/src/test/java"; do
    OLD_DIR="$SRC_ROOT/com/harness/template"
    if [ -d "$OLD_DIR" ]; then
        TMP_DIR="$SRC_ROOT/__pkg_tmp__"
        mv "$OLD_DIR" "$TMP_DIR"
        rmdir "$SRC_ROOT/com/harness" 2>/dev/null || true
        rmdir "$SRC_ROOT/com" 2>/dev/null || true
        mkdir -p "$SRC_ROOT/$PKG_PATH"
        mv "$TMP_DIR"/* "$SRC_ROOT/$PKG_PATH/"
        rmdir "$TMP_DIR"
    fi
done

# Generate a starter README for the new project
cat << EOF > "$DEST_DIR/README.md"
# $PROJECT_NAME

Bootstrapped with **java-agent-harness** (Java 21, Maven Wrapper, ArchUnit, Spotless, SpotBugs, JaCoCo, Gitleaks, and DevContainer sandbox).

## Quick Start
\`\`\`bash
just doctor         # Check environment health
just check          # Run formatting, static analysis, ArchUnit, tests & coverage
just sandbox-check  # Run all checks inside the isolated Docker sandbox
just run            # Build JAR and run application
\`\`\`
EOF

# Set permissions, initialize Git, activate hooks, and create initial commit
cd "$DEST_DIR"
chmod +x mvnw scripts/*.sh .githooks/*

git init -b main
git config core.hooksPath .githooks

if ! git config user.name >/dev/null 2>&1; then
    echo "WARN: git user.name not configured globally; setting local fallback."
    git config user.name "Developer"
    git config user.email "dev@example.com"
fi

echo "==> Running environment diagnostics..."
bash scripts/doctor.sh

echo "==> Creating initial commit (validating pre-commit and commit-msg hooks)..."
git add .
git commit -m "chore: bootstrap ${PROJECT_NAME} from java-agent-harness"

echo ""
echo "Project '$PROJECT_NAME' created successfully at: $DEST_DIR"
echo "Next steps:"
echo "  cd $DEST_DIR"
echo "  just doctor"
echo "  git checkout -b feat/my-feature"
echo "  just sandbox-shell"
